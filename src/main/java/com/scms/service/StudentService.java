package com.scms.service;

import com.scms.dao.StudentDAO;
import com.scms.model.Student;

import java.time.LocalDate;
import java.util.List;

public class StudentService {

    private final StudentDAO studentDAO = new StudentDAO();

    public Student addStudent(String name, String email, LocalDate dob) throws Exception {
        if (name == null || name.isBlank())  throw new IllegalArgumentException("Name is required.");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email is required.");
        if (!email.contains("@"))            throw new IllegalArgumentException("Invalid email format.");
        if (dob == null || dob.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date of birth must be in the past.");

        Student s = new Student(name.trim(), email.trim().toLowerCase(), dob);
        studentDAO.addStudent(s);
        return s;
    }

    public Student getStudent(int id) throws Exception {
        Student s = studentDAO.getStudentById(id);
        if (s == null) throw new IllegalArgumentException("Student ID " + id + " not found.");
        return s;
    }

    public List<Student> getAllStudents() throws Exception {
        return studentDAO.getAllStudents();
    }

    public Student updateStudent(int id, String name, String email, LocalDate dob) throws Exception {
        Student s = getStudent(id);
        if (name  != null && !name.isBlank())  s.setName(name.trim());
        if (email != null && !email.isBlank()) s.setEmail(email.trim().toLowerCase());
        if (dob   != null)                     s.setDob(dob);
        studentDAO.updateStudent(s);
        return s;
    }

    public void deleteStudent(int id) throws Exception {
        getStudent(id);   // throws if not found
        studentDAO.deleteStudent(id);
    }

    public int[] batchInsertStudents(List<Student> students) throws Exception {
        if (students == null || students.isEmpty())
            throw new IllegalArgumentException("Student list is empty.");
        return studentDAO.batchInsertStudents(students);
    }
}
