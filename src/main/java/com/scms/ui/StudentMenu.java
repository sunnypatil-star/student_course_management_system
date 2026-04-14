package com.scms.ui;

import com.scms.model.Enrollment;
import com.scms.model.Student;
import com.scms.service.CourseService;
import com.scms.service.EnrollmentService;
import com.scms.service.StudentService;
import com.scms.util.ConsoleHelper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StudentMenu {

    private final StudentService    studentService    = new StudentService();
    private final CourseService     courseService     = new CourseService();
    private final EnrollmentService enrollmentService = new EnrollmentService();

    private Student currentStudent = null;

    public void show() {
        while (true) {
            ConsoleHelper.header("STUDENT PORTAL");
            System.out.println("  1. Register / Login");
            System.out.println("  2. Update My Profile");
            System.out.println("  3. Browse Available Courses");
            System.out.println("  4. Enroll in Course");
            System.out.println("  5. Enroll in Multiple Courses (Savepoints)");
            System.out.println("  6. View My Enrollments & Grades");
            System.out.println("  7. View My GPA");
            System.out.println("  0. Back");

            String choice = ConsoleHelper.prompt("\n  Enter choice: ");
            try {
                switch (choice) {
                    case "1" -> loginOrRegister();
                    case "2" -> updateProfile();
                    case "3" -> browseCourses();
                    case "4" -> enrollInCourse();
                    case "5" -> enrollMultiple();
                    case "6" -> viewGrades();
                    case "7" -> viewGpa();
                    case "0" -> { return; }
                    default  -> ConsoleHelper.error("Invalid option.");
                }
            } catch (Exception e) {
                ConsoleHelper.error(e.getMessage());
            }
            ConsoleHelper.pause();
        }
    }

    // ── Login / Register ──────────────────────────────────────────────────────
    private void loginOrRegister() throws Exception {
        ConsoleHelper.header("REGISTER / LOGIN");
        System.out.println("  1. Login with Student ID   2. Register New Account");
        String c = ConsoleHelper.prompt("  Choice: ");

        if ("1".equals(c)) {
            int id = ConsoleHelper.promptInt("  Student ID: ");
            currentStudent = studentService.getStudent(id);
            ConsoleHelper.success("Welcome back, " + currentStudent.getName() + "!");
        } else {
            String name  = ConsoleHelper.prompt("  Full Name: ");
            String email = ConsoleHelper.prompt("  Email: ");
            String dob   = ConsoleHelper.prompt("  Date of Birth (YYYY-MM-DD): ");
            currentStudent = studentService.addStudent(name, email, LocalDate.parse(dob));
            ConsoleHelper.success("Registered! Your Student ID is: " + currentStudent.getId());
        }
    }

    // ── Profile update ────────────────────────────────────────────────────────
    private void updateProfile() throws Exception {
        requireLogin();
        ConsoleHelper.header("UPDATE PROFILE");
        System.out.println("  Current: " + currentStudent);
        String name  = ConsoleHelper.prompt("  New name (blank=keep): ");
        String email = ConsoleHelper.prompt("  New email (blank=keep): ");
        String dob   = ConsoleHelper.prompt("  New DOB (blank=keep): ");
        currentStudent = studentService.updateStudent(
                currentStudent.getId(),
                name.isEmpty()  ? null : name,
                email.isEmpty() ? null : email,
                dob.isEmpty()   ? null : LocalDate.parse(dob));
        ConsoleHelper.success("Profile updated.");
    }

    // ── Browse courses ────────────────────────────────────────────────────────
    private void browseCourses() throws Exception {
        ConsoleHelper.header("AVAILABLE COURSES");
        ConsoleHelper.printCourses(courseService.getAllCourses());
    }

    // ── Enroll single ─────────────────────────────────────────────────────────
    private void enrollInCourse() throws Exception {
        requireLogin();
        ConsoleHelper.printCourses(courseService.getAllCourses());
        int courseId = ConsoleHelper.promptInt("  Enter Course ID to enroll: ");
        int id = enrollmentService.enrollStudent(currentStudent.getId(), courseId);
        ConsoleHelper.success("Enrolled successfully! Enrollment ID: " + id);
    }

    // ── Enroll multiple (savepoints demo) ────────────────────────────────────
    private void enrollMultiple() throws Exception {
        requireLogin();
        ConsoleHelper.printCourses(courseService.getAllCourses());
        String input = ConsoleHelper.prompt("  Enter Course IDs (comma-separated, e.g. 1,2,3): ");
        List<Integer> courseIds = Arrays.stream(input.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        System.out.println("  Processing multi-enrollment with savepoints...");
        enrollmentService.enrollMultiple(currentStudent.getId(), courseIds);
        ConsoleHelper.success("Multi-enroll complete.");
    }

    // ── View grades ───────────────────────────────────────────────────────────
    private void viewGrades() throws Exception {
        requireLogin();
        ConsoleHelper.header("MY ENROLLMENTS & GRADES");
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(currentStudent.getId());
        ConsoleHelper.printEnrollments(enrollments);
    }

    // ── View GPA via DB function ──────────────────────────────────────────────
    private void viewGpa() throws Exception {
        requireLogin();
        BigDecimal gpa = enrollmentService.getGpa(currentStudent.getId());
        ConsoleHelper.header("MY GPA");
        System.out.printf("  Student  : %s (ID: %d)%n", currentStudent.getName(), currentStudent.getId());
        System.out.printf("  GPA      : %.2f / 100%n", gpa);
        System.out.printf("  (via get_student_avg() PostgreSQL function)%n");
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void requireLogin() {
        if (currentStudent == null)
            throw new IllegalStateException("Please login or register first (Option 1).");
    }
}
