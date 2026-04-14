package com.scms.util;

import com.scms.model.Course;
import com.scms.model.Enrollment;
import com.scms.model.Student;

import java.util.List;
import java.util.Scanner;

public class ConsoleHelper {

    public static final Scanner SCANNER = new Scanner(System.in);

    // ── Prompts ───────────────────────────────────────────────────────────────
    public static String prompt(String msg) {
        System.out.print(msg);
        return SCANNER.nextLine().trim();
    }

    public static int promptInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(SCANNER.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ✗ Please enter a valid number.");
            }
        }
    }

    public static double promptDouble(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Double.parseDouble(SCANNER.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ✗ Please enter a valid decimal number.");
            }
        }
    }

    // ── Tables ────────────────────────────────────────────────────────────────
    public static void printStudents(List<Student> students) {
        if (students.isEmpty()) { System.out.println("  (no students found)"); return; }
        String line = "  +" + "─".repeat(6) + "+" + "─".repeat(22) + "+" + "─".repeat(30) + "+" + "─".repeat(14) + "+";
        System.out.println(line);
        System.out.printf("  | %-4s | %-20s | %-28s | %-12s |%n", "ID", "Name", "Email", "DOB");
        System.out.println(line);
        for (Student s : students) {
            System.out.printf("  | %-4d | %-20s | %-28s | %-12s |%n",
                    s.getId(), s.getName(), s.getEmail(), s.getDob());
        }
        System.out.println(line);
    }

    public static void printCourses(List<Course> courses) {
        if (courses.isEmpty()) { System.out.println("  (no courses found)"); return; }
        String line = "  +" + "─".repeat(6) + "+" + "─".repeat(32) + "+" + "─".repeat(10) + "+";
        System.out.println(line);
        System.out.printf("  | %-4s | %-30s | %-8s |%n", "ID", "Course Name", "Credits");
        System.out.println(line);
        for (Course c : courses) {
            System.out.printf("  | %-4d | %-30s | %-8d |%n", c.getId(), c.getName(), c.getCredits());
        }
        System.out.println(line);
    }

    public static void printEnrollments(List<Enrollment> enrollments) {
        if (enrollments.isEmpty()) { System.out.println("  (no enrollments found)"); return; }
        String line = "  +" + "─".repeat(6) + "+" + "─".repeat(22) + "+" + "─".repeat(32) + "+" + "─".repeat(8) + "+";
        System.out.println(line);
        System.out.printf("  | %-4s | %-20s | %-30s | %-6s |%n", "ID", "Student", "Course", "Grade");
        System.out.println(line);
        for (Enrollment e : enrollments) {
            System.out.printf("  | %-4d | %-20s | %-30s | %-6s |%n",
                    e.getId(), e.getStudentName(), e.getCourseName(),
                    e.getGrade() != null ? e.getGrade().toPlainString() : "N/A");
        }
        System.out.println(line);
    }

    // ── Messages ──────────────────────────────────────────────────────────────
    public static void success(String msg) { System.out.println("  ✓ " + msg); }
    public static void error(String msg)   { System.out.println("  ✗ Error: " + msg); }
    public static void info(String msg)    { System.out.println("  ℹ " + msg); }

    public static void header(String title) {
        System.out.println("\n  ══════════════════════════════════════");
        System.out.println("    " + title);
        System.out.println("  ══════════════════════════════════════");
    }

    public static void pause() {
        System.out.print("\n  [Press Enter to continue]");
        SCANNER.nextLine();
    }
}
