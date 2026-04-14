package com.scms.dao;

import com.scms.config.DBConfig;
import com.scms.model.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    // =========================================================================
    // CREATE
    // =========================================================================
    public int addCourse(Course c) throws Exception {
        String sql = "INSERT INTO courses (name, credits) VALUES (?, ?) RETURNING id";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setInt(2, c.getCredits());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                c.setId(id);
                return id;
            }
            throw new SQLException("Insert failed.");
        }
    }

    // =========================================================================
    // READ ALL (Statement)
    // =========================================================================
    public List<Course> getAllCourses() throws Exception {
        List<Course> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM courses ORDER BY id")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // =========================================================================
    // READ BY ID
    // =========================================================================
    public Course getCourseById(int id) throws Exception {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
            return null;
        }
    }

    // =========================================================================
    // UPDATE
    // =========================================================================
    public boolean updateCourse(Course c) throws Exception {
        String sql = "UPDATE courses SET name = ?, credits = ? WHERE id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setInt(2, c.getCredits());
            ps.setInt(3, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // DELETE
    // =========================================================================
    public boolean deleteCourse(int id) throws Exception {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // MAPPER
    // =========================================================================
    private Course map(ResultSet rs) throws SQLException {
        return new Course(rs.getInt("id"), rs.getString("name"), rs.getInt("credits"));
    }
}
