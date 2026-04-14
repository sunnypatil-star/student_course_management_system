package com.scms.service;

import com.scms.dao.EnrollmentDAO;
import com.scms.model.Enrollment;

import java.math.BigDecimal;
import java.util.List;

public class EnrollmentService {

    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    public int enrollStudent(int studentId, int courseId) throws Exception {
        return enrollmentDAO.enrollStudent(studentId, courseId);
    }

    public void enrollMultiple(int studentId, List<Integer> courseIds) throws Exception {
        enrollmentDAO.enrollMultiple(studentId, courseIds);
    }

    public void assignGrade(int studentId, int courseId, double grade) throws Exception {
        if (grade < 0 || grade > 100) throw new IllegalArgumentException("Grade must be 0-100.");
        BigDecimal bd = BigDecimal.valueOf(grade);
        // Uses stored procedure via CallableStatement
        enrollmentDAO.assignGradeProcedure(studentId, courseId, bd);
    }

    public BigDecimal getGpa(int studentId) throws Exception {
        return enrollmentDAO.getStudentGpa(studentId);
    }

    public void deleteEnrollment(int id) throws Exception {
        if (!enrollmentDAO.deleteEnrollment(id))
            throw new IllegalArgumentException("Enrollment ID " + id + " not found.");
    }

    public List<Enrollment> getEnrollmentsByStudent(int studentId) throws Exception {
        return enrollmentDAO.getEnrollmentsByStudent(studentId);
    }

    public List<Enrollment> getAllEnrollments() throws Exception {
        return enrollmentDAO.getAllEnrollments();
    }
}
