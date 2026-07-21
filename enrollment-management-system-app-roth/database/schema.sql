-- Create Database
CREATE DATABASE IF NOT EXISTS school_management;
USE school_management;

-- 1. Genders Table
CREATE TABLE genders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    gender_name VARCHAR(20) NOT NULL
);

-- 2. Roles Table
CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL
);

-- 3. Users Table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    gender_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (gender_id) REFERENCES genders(id) ON DELETE SET NULL
);

-- 4. User Roles (Junction Table)
CREATE TABLE user_roles (
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- 5. Authentication Table
CREATE TABLE authentication (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    last_login DATETIME NULL,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 6. Year Levels Table
CREATE TABLE year_levels (
    id INT AUTO_INCREMENT PRIMARY KEY,
    level_name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 7. Majors Table
CREATE TABLE majors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    major_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 8. Student Profiles Table
CREATE TABLE student_profiles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    student_number VARCHAR(30) UNIQUE NOT NULL,
    year_level_id INT,
    major_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (year_level_id) REFERENCES year_levels(id) ON DELETE SET NULL,
    FOREIGN KEY (major_id) REFERENCES majors(id) ON DELETE SET NULL
);

-- 9. Teacher Profiles Table
CREATE TABLE teacher_profiles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    employee_number VARCHAR(30) UNIQUE NOT NULL,
    department VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 10. Courses Table
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) UNIQUE NOT NULL,
    course_name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 11. Course Sessions Table
CREATE TABLE course_sessions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    teacher_id INT,
    session_name VARCHAR(50) NOT NULL,
    day_of_week ENUM('Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (teacher_id) REFERENCES teacher_profiles(id) ON DELETE SET NULL
);

-- 12. Enrollments Table
CREATE TABLE enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_session_id INT NOT NULL,
    enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('enrolled', 'dropped', 'completed', 'failed') DEFAULT 'enrolled',
    FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (course_session_id) REFERENCES course_sessions(id) ON DELETE CASCADE
);
-- 1. Insert Genders
INSERT INTO genders (gender_name) VALUES
('Male'),
('Female');


-- 2. Insert Roles
INSERT INTO roles (role_name) VALUES
('Administrator'),
('Teacher'),
('Student');

-- 3. Insert Users
INSERT INTO users (first_name, last_name, gender_id) VALUES
('Alice', 'Smith', 2),      -- User 1: Student
('Bob', 'Johnson', 1),     -- User 2: Student
('Charlie', 'Brown', 1),   -- User 3: Student
('Dr. Sarah', 'Connor', 2),-- User 4: Teacher
('Prof. Alan', 'Turing', 1);-- User 5: Teacher

-- 4. Assign User Roles
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 3), -- Alice as Student
(2, 3), -- Bob as Student
(3, 3), -- Charlie as Student
(4, 2), -- Dr. Sarah as Teacher
(5, 2); -- Prof. Alan as Teacher

-- 5. Insert Authentication Credentials
INSERT INTO authentication (user_id, email, password_hash, last_login, is_active) VALUES
(1, 'alice.smith', 'student123', '2026-03-01 09:30:00', 1),
(2, 'bob.johnson', 'student123', '2026-03-02 11:15:00', 1),
(3, 'charlie.brown', 'student123', NULL, 1),
(4, 'sarah.connor', 'teacher123', '2026-03-02 08:00:00', 1),
(5, 'alan.turing', 'teacher123', '2026-03-02 14:20:00', 1);

-- 6. Insert Year Levels
INSERT INTO year_levels (level_name) VALUES
('Freshman'),
('Sophomore'),
('Junior'),
('Senior');

-- 7. Insert Majors
INSERT INTO majors (major_name) VALUES
('Computer Science'),
('Data Science'),
('Electrical Engineering');

-- 8. Insert Student Profiles
INSERT INTO student_profiles (user_id, student_number, year_level_id, major_id) VALUES
(1, 'STU-2024-001', 2, 1), -- Alice: Sophomore, CS
(2, 'STU-2024-002', 1, 2), -- Bob: Freshman, Data Science
(3, 'STU-2023-089', 3, 3); -- Charlie: Junior, EE

-- 9. Insert Teacher Profiles
INSERT INTO teacher_profiles (user_id, employee_number, department) VALUES
(4, 'EMP-1001', 'Computer Science Department'),
(5, 'EMP-1002', 'Mathematics & AI Department');

-- 10. Insert Courses
INSERT INTO courses (course_code, course_name, description) VALUES
('CS101', 'Introduction to Computer Science', 'Fundamental principles of programming and algorithmic thinking.'),
('CS301', 'Database Systems', 'Design, implementation, and management of relational databases.'),
('DS201', 'Data Structures & Algorithms', 'Study of foundational data structures and algorithm analysis.');

-- 11. Insert Course Sessions
INSERT INTO course_sessions (course_id, teacher_id, session_name, day_of_week, start_time, end_time, room) VALUES
(1, 1, 'CS101 - Morning Lecture', 'Monday', '09:00:00', '10:30:00', 'Hall A'),
(2, 1, 'CS301 - Lab Session', 'Wednesday', '13:00:00', '15:00:00', 'Lab 204'),
(3, 2, 'DS201 - Afternoon Lecture', 'Tuesday', '11:00:00', '12:30:00', 'Hall C');

-- 12. Insert Enrollments
INSERT INTO enrollments (student_id, course_session_id, status) VALUES
(1, 1, 'enrolled'), -- Alice enrolled in CS101 Lecture
(1, 2, 'enrolled'), -- Alice enrolled in CS301 Lab
(2, 1, 'enrolled'), -- Bob enrolled in CS101 Lecture
(3, 3, 'enrolled'); -- Charlie enrolled in DS201 Lecture
