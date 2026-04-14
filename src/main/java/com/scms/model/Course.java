package com.scms.model;

public class Course {

    private int    id;
    private String name;
    private int    credits;

    public Course() {}

    public Course(String name, int credits) {
        this.name    = name;
        this.credits = credits;
    }

    public Course(int id, String name, int credits) {
        this(name, credits);
        this.id = id;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────
    public int    getId()      { return id; }
    public String getName()    { return name; }
    public int    getCredits() { return credits; }

    public void setId(int id)          { this.id = id; }
    public void setName(String name)   { this.name = name; }
    public void setCredits(int c)      { this.credits = c; }

    @Override
    public String toString() {
        return String.format("Course{id=%d, name='%s', credits=%d}", id, name, credits);
    }
}
