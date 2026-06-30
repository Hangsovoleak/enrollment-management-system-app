-- =========================================================================
-- ENROLLMENT MANAGEMENT SYSTEM - MYSQL DATABASE SCHEMA SCRIPT
-- =========================================================================

CREATE DATABASE IF NOT EXISTS enrollment_management_system;
USE enrollment_management_system;

-- Drop tables in reverse dependency order if they exist
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS teachers;

-- =========================
-- Teachers Table
-- =========================
CREATE TABLE teachers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(45) NOT NULL,
    last_name VARCHAR(45) NOT NULL,
    username_or_email VARCHAR(45) NOT NULL UNIQUE,
    password VARCHAR(45) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================
-- Students Table
-- =========================
CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(45) NOT NULL,
    last_name VARCHAR(45) NOT NULL,
    username_or_email VARCHAR(45) NOT NULL UNIQUE,
    password VARCHAR(45) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================
-- Courses Table
-- =========================
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(45) NOT NULL,
    description VARCHAR(200),
    schedule_time VARCHAR(45) NOT NULL,
    room VARCHAR(45) NOT NULL,
    teacher_id INT NOT NULL,

    CONSTRAINT fk_course_teacher
        FOREIGN KEY (teacher_id)
        REFERENCES teachers(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================
-- Enrollments Table
-- =========================
CREATE TABLE enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,

    CONSTRAINT uq_student_course UNIQUE(student_id, course_id),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES students(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =========================================================================
-- SEED DATA (INITIAL ACCOUNTS & TEST DATA)
-- =========================================================================

INSERT INTO teachers (first_name, last_name, username_or_email, password) VALUES
('Sarah', 'Smith', 'teacher_smith', 'teacher123'),
('David', 'Jones', 'teacher_jones', 'teacher123');

INSERT INTO students (first_name, last_name, username_or_email, password) VALUES
('Alice', 'Cooper', 'student_alice', 'student123'),
('Bob', 'Miller', 'student_bob', 'student123');

INSERT INTO courses (course_name, description, schedule_time, room, teacher_id) VALUES
('Introduction to Computer Science', 'Basic programming concepts and Java structures.', 'Monday 09:00 - 11:00', 'Room 101', 1),
('Calculus I', 'Limits, continuity, derivatives, and integral calculus.', 'Tuesday 10:30 - 12:30', 'Room 202', 2),
('Web Development Basics', 'Full stack HTML, CSS, JavaScript and server basics.', 'Wednesday 14:00 - 16:00', 'Room 101', 1),
('Database Systems', 'SQL design, normalization, joins, and transactions.', 'Thursday 09:00 - 11:00', 'Room 303', 2);

INSERT INTO enrollments (student_id, course_id) VALUES
(1, 1),
(1, 2),
(2, 2);
