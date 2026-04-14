package com.scms.dao;

import com.scms.config.DBConfig;
import com.scms.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // =========================================================================
    // CREATE (PreparedStatement)
    // =========================================================================
    public int addStudent(Student s) throws Exception {
        String sql = "INSERT INTO students (name, email, dob) VALUES (?, ?, ?) RETURNING id";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setDate(3, Date.valueOf(s.getDob()));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                s.setId(id);
                return id;
            }
            throw new SQLException("Insert failed, no ID returned.");
        }
    }

    // =========================================================================
    // READ ALL (Statement - basic select demo)
    // =========================================================================
    public List<Student> getAllStudents() throws Exception {
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM students ORDER BY id")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    // =========================================================================
    // READ BY ID (PreparedStatement)
    // =========================================================================
    public Student getStudentById(int id) throws Exception {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
            return null;
        }
    }

    // =========================================================================
    // READ BY EMAIL
    // =========================================================================
    public Student getStudentByEmail(String email) throws Exception {
        String sql = "SELECT * FROM students WHERE email = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
            return null;
        }
    }

    // =========================================================================
    // UPDATE (PreparedStatement)
    // =========================================================================
    public boolean updateStudent(Student s) throws Exception {
        String sql = "UPDATE students SET name = ?, email = ?, dob = ? WHERE id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setDate(3, Date.valueOf(s.getDob()));
            ps.setInt(4, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // DELETE (PreparedStatement)
    // =========================================================================
    public boolean deleteStudent(int id) throws Exception {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // BATCH INSERT
    // =========================================================================
    public int[] batchInsertStudents(List<Student> students) throws Exception {
        String sql = "INSERT INTO students (name, email, dob) VALUES (?, ?, ?)";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);
            try {
                for (Student s : students) {
                    ps.setString(1, s.getName());
                    ps.setString(2, s.getEmail());
                    ps.setDate(3, Date.valueOf(s.getDob()));
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                con.commit();
                System.out.println("[Batch] Inserted " + results.length + " students.");
                return results;
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // =========================================================================
    // MAPPER
    // =========================================================================
    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getDate("dob").toLocalDate()
        );
    }
}
