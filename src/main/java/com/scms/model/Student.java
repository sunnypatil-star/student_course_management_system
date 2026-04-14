package com.scms.model;

import java.time.LocalDate;

public class Student {

    private int id;
    private String name;
    private String email;
    private LocalDate dob;

    public Student() {}

    public Student(String name, String email, LocalDate dob) {
        this.name  = name;
        this.email = email;
        this.dob   = dob;
    }

    public Student(int id, String name, String email, LocalDate dob) {
        this(name, email, dob);
        this.id = id;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────
    public int       getId()    { return id; }
    public String    getName()  { return name; }
    public String    getEmail() { return email; }
    public LocalDate getDob()   { return dob; }

    public void setId(int id)          { this.id = id; }
    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setDob(LocalDate dob)  { this.dob = dob; }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', email='%s', dob=%s}",
                id, name, email, dob);
    }
}
