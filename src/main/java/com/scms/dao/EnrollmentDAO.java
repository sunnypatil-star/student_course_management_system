package com.scms.dao;

import com.scms.config.DBConfig;
import com.scms.model.Enrollment;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    // =========================================================================
    // ENROLL (single - with transaction)
    // =========================================================================
    public int enrollStudent(int studentId, int courseId) throws Exception {
        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?) RETURNING id";
        try (Connection con = DBConfig.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                ResultSet rs = ps.executeQuery();
                con.commit();
                if (rs.next()) return rs.getInt(1);
                throw new SQLException("Enrollment failed.");
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // =========================================================================
    // ENROLL MULTIPLE (transaction + savepoints)
    // =========================================================================
    public void enrollMultiple(int studentId, List<Integer> courseIds) throws Exception {
        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";
        try (Connection con = DBConfig.getConnection()) {
            con.setAutoCommit(false);
            List<Savepoint> savepoints = new ArrayList<>();
            List<String>   results    = new ArrayList<>();

            try {
                for (int courseId : courseIds) {
                    Savepoint sp = con.setSavepoint("sp_course_" + courseId);
                    savepoints.add(sp);
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, studentId);
                        ps.setInt(2, courseId);
                        ps.executeUpdate();
                        results.add("  ✓ Enrolled in course " + courseId);
                    } catch (SQLException e) {
                        con.rollback(sp);   // roll back only this enrollment
                        results.add("  ✗ Skipped course " + courseId + " (" + e.getMessage() + ")");
                    }
                }
                con.commit();
                results.forEach(System.out::println);
                System.out.println("[Transaction] Multi-enroll committed.");
            } catch (Exception e) {
                con.rollback();
                System.out.println("[Transaction] Rolled back all enrollments.");
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // =========================================================================
    // UPDATE GRADE (PreparedStatement)
    // =========================================================================
    public boolean updateGrade(int studentId, int courseId, BigDecimal grade) throws Exception {
        String sql = "UPDATE enrollments SET grade = ? WHERE student_id = ? AND course_id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, grade);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // ASSIGN GRADE via stored procedure (CallableStatement)
    // =========================================================================
    public void assignGradeProcedure(int studentId, int courseId, BigDecimal grade) throws Exception {
        String sql = "CALL assign_grade(?, ?, ?)";
        try (Connection con = DBConfig.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, studentId);
            cs.setInt(2, courseId);
            cs.setBigDecimal(3, grade);
            cs.execute();
            System.out.println("[CallableStatement] assign_grade executed successfully.");
        }
    }

    // =========================================================================
    // GET STUDENT GPA via function (CallableStatement)
    // =========================================================================
    public BigDecimal getStudentGpa(int studentId) throws Exception {
        String sql = "{ ? = CALL get_student_avg(?) }";
        try (Connection con = DBConfig.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.NUMERIC);
            cs.setInt(2, studentId);
            cs.execute();
            BigDecimal gpa = cs.getBigDecimal(1);
            return gpa != null ? gpa : BigDecimal.ZERO;
        }
    }

    // =========================================================================
    // DELETE ENROLLMENT
    // =========================================================================
    public boolean deleteEnrollment(int id) throws Exception {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // VIEW ENROLLMENTS BY STUDENT (joined)
    // =========================================================================
    public List<Enrollment> getEnrollmentsByStudent(int studentId) throws Exception {
        String sql = """
                SELECT e.id, e.student_id, e.course_id, e.grade,
                       s.name AS student_name, c.name AS course_name
                FROM   enrollments e
                JOIN   students s ON s.id = e.student_id
                JOIN   courses  c ON c.id = e.course_id
                WHERE  e.student_id = ?
                ORDER BY c.name
                """;
        List<Enrollment> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapJoined(rs));
        }
        return list;
    }

    // =========================================================================
    // VIEW ALL ENROLLMENTS (joined)
    // =========================================================================
    public List<Enrollment> getAllEnrollments() throws Exception {
        String sql = """
                SELECT e.id, e.student_id, e.course_id, e.grade,
                       s.name AS student_name, c.name AS course_name
                FROM   enrollments e
                JOIN   students s ON s.id = e.student_id
                JOIN   courses  c ON c.id = e.course_id
                ORDER BY s.name, c.name
                """;
        List<Enrollment> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapJoined(rs));
        }
        return list;
    }

    // =========================================================================
    // MAPPERS
    // =========================================================================
    private Enrollment mapJoined(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getInt("course_id"),
                rs.getBigDecimal("grade")
        );
        e.setStudentName(rs.getString("student_name"));
        e.setCourseName(rs.getString("course_name"));
        return e;
    }
}
