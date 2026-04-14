package com.scms.model;

import java.math.BigDecimal;

public class Enrollment {

    private int        id;
    private int        studentId;
    private int        courseId;
    private BigDecimal grade;

    // Joined fields (for display)
    private String studentName;
    private String courseName;

    public Enrollment() {}

    public Enrollment(int studentId, int courseId) {
        this.studentId = studentId;
        this.courseId  = courseId;
    }

    public Enrollment(int id, int studentId, int courseId, BigDecimal grade) {
        this(studentId, courseId);
        this.id    = id;
        this.grade = grade;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────
    public int        getId()          { return id; }
    public int        getStudentId()   { return studentId; }
    public int        getCourseId()    { return courseId; }
    public BigDecimal getGrade()       { return grade; }
    public String     getStudentName() { return studentName; }
    public String     getCourseName()  { return courseName; }

    public void setId(int id)                  { this.id = id; }
    public void setStudentId(int sid)          { this.studentId = sid; }
    public void setCourseId(int cid)           { this.courseId = cid; }
    public void setGrade(BigDecimal grade)     { this.grade = grade; }
    public void setStudentName(String sn)      { this.studentName = sn; }
    public void setCourseName(String cn)       { this.courseName = cn; }

    @Override
    public String toString() {
        return String.format("Enrollment{id=%d, student='%s', course='%s', grade=%s}",
                id,
                studentName != null ? studentName : String.valueOf(studentId),
                courseName  != null ? courseName  : String.valueOf(courseId),
                grade != null ? grade : "N/A");
    }
}
