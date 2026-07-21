create database enrollment_management;
use enrollment_management;

CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE genders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    gender_name VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,

    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,

    gender_id INT NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (gender_id)
        REFERENCES genders(id)
);

CREATE TABLE authentication (
    id INT AUTO_INCREMENT PRIMARY KEY,

    user_id INT NOT NULL UNIQUE,

    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    last_login DATETIME NULL,

    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);


CREATE TABLE user_roles (

    user_id INT NOT NULL,
    role_id INT NOT NULL,

    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY(user_id, role_id),

    FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    FOREIGN KEY (role_id)
        REFERENCES roles(id)
);

CREATE TABLE majors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    major_name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE year_levels (
    id INT AUTO_INCREMENT PRIMARY KEY,
    level_name VARCHAR(50) NOT NULL UNIQUE, -- e.g., 'Freshman', 'Sophomore', or 'Year 1', 'Year 2'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE student_profiles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    student_number VARCHAR(30) NOT NULL UNIQUE,

    -- Replaced old fields with foreign keys
    year_level_id INT,
    major_id INT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    FOREIGN KEY (year_level_id)
        REFERENCES year_levels(id)
        ON DELETE SET NULL, -- Keeps the profile if a year level is deleted

    FOREIGN KEY (major_id)
        REFERENCES majors(id)
        ON DELETE SET NULL -- Keeps the profile if a major is deleted/renamed
);

CREATE TABLE teacher_profiles (

    id INT AUTO_INCREMENT PRIMARY KEY,

    user_id INT NOT NULL UNIQUE,

    employee_number VARCHAR(30) NOT NULL UNIQUE,

    department VARCHAR(100),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE courses (

    id INT AUTO_INCREMENT PRIMARY KEY,

    course_code VARCHAR(20) NOT NULL UNIQUE,

    course_name VARCHAR(100) NOT NULL,

    description TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE course_sessions (

    id INT AUTO_INCREMENT PRIMARY KEY,

    course_id INT NOT NULL,

    teacher_id INT NOT NULL,

    session_name VARCHAR(50),

    day_of_week ENUM(
        'Monday',
        'Tuesday',
        'Wednesday',
        'Thursday',
        'Friday',
        'Saturday',
        'Sunday'
    ) NOT NULL,

    start_time TIME NOT NULL,

    end_time TIME NOT NULL,

    room VARCHAR(50),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (course_id)
        REFERENCES courses(id),

    FOREIGN KEY (teacher_id)
        REFERENCES teacher_profiles(id)
);


CREATE TABLE enrollments (

    id INT AUTO_INCREMENT PRIMARY KEY,

    student_id INT NOT NULL,

    course_session_id INT NOT NULL,

    enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    status ENUM(
        'Enrolled',
        'Completed',
        'Dropped'
    ) DEFAULT 'Enrolled',

    UNIQUE(student_id, course_session_id),

    FOREIGN KEY (student_id)
        REFERENCES student_profiles(id)
        ON DELETE CASCADE,

    FOREIGN KEY (course_session_id)
        REFERENCES course_sessions(id)
        ON DELETE CASCADE
);
INSERT INTO roles (role_name) VALUES
('Admin'),
('Teacher'),
('Student');

INSERT INTO genders (gender_name) VALUES
('Male'),
('Female');

INSERT INTO majors (major_name) VALUES
('Java'),
('WTC'),
('DSA'),
('DataCom'),
('English'),
('OOAD');

INSERT INTO year_levels (level_name) VALUES
('Year 1'),
('Year 2'),
('Year 3'),
('Year 4');

INSERT INTO users (first_name, last_name, gender_id) VALUES
('Sopha','Danika',2),
('Yin','Soriya',2),
('Yean','Yan',2),
('Ret','Makara',1),
('Rorn','Hangsovoleak',2),
('Long','Porty',1),
('Heng','Lyhorng',2),
('Mon','Narea',1),
('Pheourn','Solyta',1),
('Thuon','Rotana',2);

INSERT INTO users (first_name, last_name, gender_id) VALUES
('Koun','Saktika',1),
('Vanthan','Sok',1),
('Bunchhum','Chea',1),
('Makara','Lim',1),
('Pheaktra','Chhim',1),
('Voleak','Nut',2);

INSERT INTO authentication(user_id,email,password_hash) VALUES
(1,'sopha.danika@student.edu','Sopha@123'),
(2,'yin.soriya@student.edu','Yin@123'),
(3,'yean.yan@student.edu','Yean@123'),
(4,'ret.makara@student.edu','Ret@123'),
(5,'rorn.hangsovoleak@student.edu','Rorn@123'),
(6,'long.porty@student.edu','Long@123'),
(7,'heng.lyhorng@student.edu','Heng@123'),
(8,'mon.narea@student.edu','Mon@123'),
(9,'pheourn.solyta@student.edu','Pheourn@123'),
(10,'thuon.rotana@student.edu','Thuon@123'),

(11,'koun.saktika@teacher.edu','Koun@123'),
(12,'vanthan.sok@teacher.edu','Vanthan@123'),
(13,'bunchhum.chea@teacher.edu','Bunchhum@123'),
(14,'makara.lim@teacher.edu','Makara@123'),
(15,'pheaktra.chhim@teacher.edu','Pheaktra@123'),
(16,'voleak.rorn@teacher.edu','Voleak@123');

INSERT INTO user_roles(user_id,role_id) VALUES
(1,3),(2,3),(3,3),(4,3),(5,3),
(6,3),(7,3),(8,3),(9,3),(10,3),

(11,2),(12,2),(13,2),(14,2),(15,2),(16,2);

INSERT INTO student_profiles
(user_id,student_number,year_level_id,major_id)
VALUES
(1,'STU2026001',1,1),
(2,'STU2026002',1,2),
(3,'STU2026003',2,3),
(4,'STU2026004',2,4),
(5,'STU2026005',3,5),
(6,'STU2026006',3,6),
(7,'STU2026007',4,1),
(8,'STU2026008',4,2),
(9,'STU2026009',2,3),
(10,'STU2026010',1,4);

INSERT INTO teacher_profiles
(user_id,employee_number,department)
VALUES
(11,'EMP001','Java'),
(12,'EMP002','WTC'),
(13,'EMP003','DSA'),
(14,'EMP004','DataCom'),
(15,'EMP005','English'),
(16,'EMP006','OOAD');

INSERT INTO courses
(course_code,course_name,description)
VALUES
('JAVA101','Java Programming','Introduction to Java'),
('WTC201','Web Technology','HTML CSS JavaScript'),
('DSA301','Data Structures','Algorithms and Data Structures'),
('DC101','Data Communication','Networking Fundamentals'),
('ENG101','English Communication','Academic English'),
('OOAD401','Object-Oriented Analysis & Design','Software Design');

INSERT INTO course_sessions
(course_id,teacher_id,session_name,day_of_week,start_time,end_time,room)
VALUES
(1,1,'Morning','Monday','08:00:00','10:00:00','A101'),
(2,2,'Morning','Tuesday','08:00:00','10:00:00','A102'),
(3,3,'Afternoon','Wednesday','13:00:00','15:00:00','B201'),
(4,4,'Morning','Thursday','08:00:00','10:00:00','B202'),
(5,5,'Afternoon','Friday','13:00:00','15:00:00','C301'),
(6,6,'Morning','Saturday','08:00:00','10:00:00','C302');

INSERT INTO enrollments
(student_id,course_session_id,status)
VALUES
(1,1,'Enrolled'),
(1,2,'Enrolled'),

(2,1,'Completed'),
(2,3,'Enrolled'),

(3,2,'Enrolled'),
(3,4,'Enrolled'),

(4,3,'Dropped'),

(5,5,'Completed'),

(6,6,'Enrolled'),

(7,1,'Enrolled'),
(7,5,'Enrolled'),

(8,2,'Completed'),

(9,4,'Enrolled'),

(10,6,'Enrolled');
