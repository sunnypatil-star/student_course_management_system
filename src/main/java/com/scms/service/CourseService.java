package com.scms.service;

import com.scms.dao.CourseDAO;
import com.scms.model.Course;

import java.util.List;

public class CourseService {

    private final CourseDAO courseDAO = new CourseDAO();

    public Course addCourse(String name, int credits) throws Exception {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Course name required.");
        if (credits <= 0) throw new IllegalArgumentException("Credits must be > 0.");
        Course c = new Course(name.trim(), credits);
        courseDAO.addCourse(c);
        return c;
    }

    public Course getCourse(int id) throws Exception {
        Course c = courseDAO.getCourseById(id);
        if (c == null) throw new IllegalArgumentException("Course ID " + id + " not found.");
        return c;
    }

    public List<Course> getAllCourses() throws Exception {
        return courseDAO.getAllCourses();
    }

    public Course updateCourse(int id, String name, Integer credits) throws Exception {
        Course c = getCourse(id);
        if (name    != null && !name.isBlank()) c.setName(name.trim());
        if (credits != null && credits > 0)     c.setCredits(credits);
        courseDAO.updateCourse(c);
        return c;
    }

    public void deleteCourse(int id) throws Exception {
        getCourse(id);
        courseDAO.deleteCourse(id);
    }
}
