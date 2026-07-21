package com.enrollment.service;

import com.enrollment.dao.StudentDAO;
import com.enrollment.dao.TeacherDAO;
import com.enrollment.model.Student;
import com.enrollment.model.Teacher;

/**
 * Service managing user authentication and active JVM user context sessions.
 */
public class AuthService {
    private static AuthService instance;
    private final StudentDAO studentDAO;
    private final TeacherDAO teacherDAO;

    private SessionUser currentUser;

    public static class SessionUser {
        private final int id;
        private final String role; // "Admin", "Teacher", "Student"
        private final String firstName;
        private final String lastName;
        private final String usernameOrEmail;

        public SessionUser(int id, String role, String firstName, String lastName, String usernameOrEmail) {
            this.id = id;
            this.role = role;
            this.firstName = firstName;
            this.lastName = lastName;
            this.usernameOrEmail = usernameOrEmail;
        }

        public int getId() { return id; }
        public String getRole() { return role; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getUsernameOrEmail() { return usernameOrEmail; }
    }

    private AuthService() {
        this.studentDAO = new StudentDAO();
        this.teacherDAO = new TeacherDAO();
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    /**
     * Verifies user credentials.
     * Checks admin hardcoded bypass, then queries students and teachers tables.
     */
    public SessionUser login(String usernameOrEmail, String password) {
        String userTrimmed = usernameOrEmail.trim();

        // 1. Admin Hardcoded Check
        if (userTrimmed.equalsIgnoreCase("admin") && password.equals("admin123")) {
            this.currentUser = new SessionUser(1, "Admin", "Admin", "User", "admin");
            return this.currentUser;
        }

        // 2. Check Students Table
        Student student = studentDAO.findByUsernameOrEmail(userTrimmed);
        if (student != null && student.getPassword().equals(password)) {
            this.currentUser = new SessionUser(
                    student.getId(),
                    "Student",
                    student.getFirstName(),
                    student.getLastName(),
                    student.getUsernameOrEmail()
            );
            return this.currentUser;
        }

        // 3. Check Teachers Table
        Teacher teacher = teacherDAO.findByUsernameOrEmail(userTrimmed);
        if (teacher != null && teacher.getPassword().equals(password)) {
            this.currentUser = new SessionUser(
                    teacher.getId(),
                    "Teacher",
                    teacher.getFirstName(),
                    teacher.getLastName(),
                    teacher.getUsernameOrEmail()
            );
            return this.currentUser;
        }

        return null;
    }

    public void logout() {
        this.currentUser = null;
    }

    public SessionUser getCurrentUser() { return currentUser; }
    public boolean isLoggedIn() { return currentUser != null; }
}
