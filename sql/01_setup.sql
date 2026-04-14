-- ============================================================
-- SCMS - Database Setup
-- Run as superuser: psql -U postgres -f 01_setup.sql
-- ============================================================

-- Create database
CREATE DATABASE studentdb;

\c studentdb;

-- ============================================================
-- TABLES
-- ============================================================

CREATE TABLE students (
    id      SERIAL PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    email   VARCHAR(150) UNIQUE NOT NULL,
    dob     DATE NOT NULL
);

CREATE TABLE courses (
    id      SERIAL PRIMARY KEY,
    name    VARCHAR(150) NOT NULL,
    credits INT NOT NULL CHECK (credits > 0)
);

CREATE TABLE enrollments (
    id         SERIAL PRIMARY KEY,
    student_id INT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    course_id  INT NOT NULL REFERENCES courses(id)  ON DELETE CASCADE,
    grade      NUMERIC(4,2) CHECK (grade >= 0 AND grade <= 100),
    UNIQUE (student_id, course_id)
);

-- ============================================================
-- STORED PROCEDURE: assign_grade
-- ============================================================

CREATE OR REPLACE PROCEDURE assign_grade(
    p_student_id INT,
    p_course_id  INT,
    p_grade      NUMERIC
)
LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM enrollments
        WHERE student_id = p_student_id AND course_id = p_course_id
    ) THEN
        RAISE EXCEPTION 'Student % is not enrolled in course %', p_student_id, p_course_id;
    END IF;

    UPDATE enrollments
    SET grade = p_grade
    WHERE student_id = p_student_id AND course_id = p_course_id;
END;
$$;

-- ============================================================
-- FUNCTION: get_student_avg (returns GPA)
-- ============================================================

CREATE OR REPLACE FUNCTION get_student_avg(p_student_id INT)
RETURNS NUMERIC
LANGUAGE plpgsql AS $$
DECLARE
    v_avg NUMERIC;
BEGIN
    SELECT AVG(grade) INTO v_avg
    FROM enrollments
    WHERE student_id = p_student_id AND grade IS NOT NULL;

    RETURN COALESCE(ROUND(v_avg, 2), 0);
END;
$$;

-- ============================================================
-- SAMPLE DATA
-- ============================================================

INSERT INTO students (name, email, dob) VALUES
    ('Alice Johnson',  'alice@university.edu',  '2001-03-15'),
    ('Bob Smith',      'bob@university.edu',    '2000-07-22'),
    ('Carol Williams', 'carol@university.edu',  '2002-01-10');

INSERT INTO courses (name, credits) VALUES
    ('Introduction to Programming', 3),
    ('Data Structures',             4),
    ('Database Systems',            3),
    ('Algorithms',                  4),
    ('Operating Systems',           3);

INSERT INTO enrollments (student_id, course_id, grade) VALUES
    (1, 1, 88.5),
    (1, 2, 75.0),
    (1, 3, 92.0),
    (2, 1, 65.0),
    (2, 4, 80.0);
