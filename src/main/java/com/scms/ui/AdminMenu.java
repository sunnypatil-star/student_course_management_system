package com.scms.ui;

import com.scms.model.Course;
import com.scms.model.Enrollment;
import com.scms.model.Student;
import com.scms.service.CourseService;
import com.scms.service.EnrollmentService;
import com.scms.service.StudentService;
import com.scms.util.ConsoleHelper;
import com.scms.util.MetadataDemo;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AdminMenu {

    private final StudentService    studentService    = new StudentService();
    private final CourseService     courseService     = new CourseService();
    private final EnrollmentService enrollmentService = new EnrollmentService();

    public void show() {
        while (true) {
            ConsoleHelper.header("ADMIN MENU");
            System.out.println("  1. Manage Students");
            System.out.println("  2. Manage Courses");
            System.out.println("  3. Manage Enrollments");
            System.out.println("  4. View All Enrollments");
            System.out.println("  5. Assign Grade (Stored Procedure)");
            System.out.println("  6. Batch Insert Students");
            System.out.println("  7. Database Metadata Demo");
            System.out.println("  8. Connection Pooling Comparison");
            System.out.println("  0. Back");

            String choice = ConsoleHelper.prompt("\n  Enter choice: ");
            try {
                switch (choice) {
                    case "1" -> manageStudents();
                    case "2" -> manageCourses();
                    case "3" -> manageEnrollments();
                    case "4" -> viewAllEnrollments();
                    case "5" -> assignGrade();
                    case "6" -> batchInsertStudents();
                    case "7" -> metadataDemo();
                    case "8" -> poolingDemo();
                    case "0" -> { return; }
                    default  -> ConsoleHelper.error("Invalid option.");
                }
            } catch (Exception e) {
                ConsoleHelper.error(e.getMessage());
            }
            ConsoleHelper.pause();
        }
    }

    // ── Students ──────────────────────────────────────────────────────────────
    private void manageStudents() throws Exception {
        ConsoleHelper.header("MANAGE STUDENTS");
        System.out.println("  1. View All   2. Add   3. Update   4. Delete   0. Back");
        String c = ConsoleHelper.prompt("  Choice: ");
        switch (c) {
            case "1" -> ConsoleHelper.printStudents(studentService.getAllStudents());
            case "2" -> {
                String name  = ConsoleHelper.prompt("  Name: ");
                String email = ConsoleHelper.prompt("  Email: ");
                String dob   = ConsoleHelper.prompt("  DOB (YYYY-MM-DD): ");
                Student s = studentService.addStudent(name, email, LocalDate.parse(dob));
                ConsoleHelper.success("Student added with ID " + s.getId());
            }
            case "3" -> {
                int    id    = ConsoleHelper.promptInt("  Student ID: ");
                String name  = ConsoleHelper.prompt("  New name (blank=keep): ");
                String email = ConsoleHelper.prompt("  New email (blank=keep): ");
                String dob   = ConsoleHelper.prompt("  New DOB (blank=keep): ");
                studentService.updateStudent(id,
                        name.isEmpty()  ? null : name,
                        email.isEmpty() ? null : email,
                        dob.isEmpty()   ? null : LocalDate.parse(dob));
                ConsoleHelper.success("Student updated.");
            }
            case "4" -> {
                int id = ConsoleHelper.promptInt("  Student ID to delete: ");
                studentService.deleteStudent(id);
                ConsoleHelper.success("Student deleted.");
            }
        }
    }

    // ── Courses ───────────────────────────────────────────────────────────────
    private void manageCourses() throws Exception {
        ConsoleHelper.header("MANAGE COURSES");
        System.out.println("  1. View All   2. Add   3. Update   4. Delete   0. Back");
        String c = ConsoleHelper.prompt("  Choice: ");
        switch (c) {
            case "1" -> ConsoleHelper.printCourses(courseService.getAllCourses());
            case "2" -> {
                String name    = ConsoleHelper.prompt("  Course Name: ");
                int    credits = ConsoleHelper.promptInt("  Credits: ");
                Course course  = courseService.addCourse(name, credits);
                ConsoleHelper.success("Course added with ID " + course.getId());
            }
            case "3" -> {
                int    id      = ConsoleHelper.promptInt("  Course ID: ");
                String name    = ConsoleHelper.prompt("  New name (blank=keep): ");
                String credStr = ConsoleHelper.prompt("  New credits (blank=keep): ");
                courseService.updateCourse(id,
                        name.isEmpty()    ? null : name,
                        credStr.isEmpty() ? null : Integer.parseInt(credStr));
                ConsoleHelper.success("Course updated.");
            }
            case "4" -> {
                int id = ConsoleHelper.promptInt("  Course ID to delete: ");
                courseService.deleteCourse(id);
                ConsoleHelper.success("Course deleted.");
            }
        }
    }

    // ── Enrollments ───────────────────────────────────────────────────────────
    private void manageEnrollments() throws Exception {
        ConsoleHelper.header("MANAGE ENROLLMENTS");
        System.out.println("  1. Enroll Student   2. Delete Enrollment   0. Back");
        String c = ConsoleHelper.prompt("  Choice: ");
        switch (c) {
            case "1" -> {
                int studentId = ConsoleHelper.promptInt("  Student ID: ");
                int courseId  = ConsoleHelper.promptInt("  Course ID: ");
                int id        = enrollmentService.enrollStudent(studentId, courseId);
                ConsoleHelper.success("Enrolled! Enrollment ID: " + id);
            }
            case "2" -> {
                int id = ConsoleHelper.promptInt("  Enrollment ID: ");
                enrollmentService.deleteEnrollment(id);
                ConsoleHelper.success("Enrollment removed.");
            }
        }
    }

    private void viewAllEnrollments() throws Exception {
        ConsoleHelper.header("ALL ENROLLMENTS");
        ConsoleHelper.printEnrollments(enrollmentService.getAllEnrollments());
    }

    // ── Grade via stored procedure ────────────────────────────────────────────
    private void assignGrade() throws Exception {
        ConsoleHelper.header("ASSIGN GRADE (via Stored Procedure)");
        int    studentId = ConsoleHelper.promptInt("  Student ID: ");
        int    courseId  = ConsoleHelper.promptInt("  Course ID: ");
        double grade     = ConsoleHelper.promptDouble("  Grade (0-100): ");
        enrollmentService.assignGrade(studentId, courseId, grade);
        ConsoleHelper.success("Grade assigned via assign_grade() procedure.");
    }

    // ── Batch insert ──────────────────────────────────────────────────────────
    private void batchInsertStudents() throws Exception {
        ConsoleHelper.header("BATCH INSERT STUDENTS");
        List<Student> batch = List.of(
            new Student("David Lee",    "david@university.edu",  LocalDate.of(2001, 5, 20)),
            new Student("Eva Martinez", "eva@university.edu",    LocalDate.of(2000, 9, 14)),
            new Student("Frank Chen",   "frank@university.edu",  LocalDate.of(2002, 3, 7)),
            new Student("Grace Kim",    "grace@university.edu",  LocalDate.of(2001, 11, 30)),
            new Student("Henry Patel",  "henry@university.edu",  LocalDate.of(2003, 1, 25))
        );
        System.out.println("  Inserting " + batch.size() + " students in batch...");
        int[] results = studentService.batchInsertStudents(batch);
        long inserted = Arrays.stream(results).filter(r -> r > 0).count();
        ConsoleHelper.success("Batch insert complete. " + inserted + "/" + batch.size() + " rows inserted.");
    }

    // ── Metadata demo ─────────────────────────────────────────────────────────
    private void metadataDemo() throws Exception {
        MetadataDemo.showDatabaseMetadata();
        MetadataDemo.showResultSetMetadata();
    }

    // ── Pool comparison ───────────────────────────────────────────────────────
    private void poolingDemo() throws Exception {
        MetadataDemo.comparePooling();
    }
}
