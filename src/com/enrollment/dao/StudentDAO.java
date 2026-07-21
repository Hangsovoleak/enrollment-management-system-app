package com.enrollment.dao;

import com.enrollment.model.Student;
import com.enrollment.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> findAll() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT sp.id, u.first_name, u.last_name, a.email AS username_or_email, a.password_hash AS password " +
                "FROM student_profiles sp " +
                "JOIN users u ON sp.user_id = u.id " +
                "JOIN authentication a ON u.id = a.user_id " +
                "ORDER BY sp.id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("username_or_email"),
                        rs.getString("password")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Student findById(int id) {
        String sql = "SELECT sp.id, u.first_name, u.last_name, a.email AS username_or_email, a.password_hash AS password " +
                "FROM student_profiles sp " +
                "JOIN users u ON sp.user_id = u.id " +
                "JOIN authentication a ON u.id = a.user_id " +
                "WHERE sp.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("username_or_email"),
                            rs.getString("password")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Student findByUsernameOrEmail(String usernameOrEmail) {
        String sql = "SELECT sp.id, u.first_name, u.last_name, a.email AS username_or_email, a.password_hash AS password " +
                "FROM authentication a " +
                "JOIN users u ON a.user_id = u.id " +
                "JOIN student_profiles sp ON u.id = sp.user_id " +
                "WHERE a.email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usernameOrEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("username_or_email"),
                            rs.getString("password")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Student student) {
        // FIXED: Added gender_id to the INSERT query so MySQL doesn't throw a default value exception
        String sqlUser = "INSERT INTO users (first_name, last_name, gender_id) VALUES (?, ?, ?)";
        String sqlAuth = "INSERT INTO authentication (user_id, email, password_hash) VALUES (?, ?, ?)";
        String sqlProfile = "INSERT INTO student_profiles (user_id, student_number) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Insert User
                int userId = -1;
                try (PreparedStatement ps = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, student.getFirstName());
                    ps.setString(2, student.getLastName());
                    ps.setInt(3, 1); // Default gender_id (Ensure ID 1 exists in your 'genders' table)
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) userId = keys.getInt(1);
                    }
                }

                // 2. Insert Auth
                try (PreparedStatement ps = conn.prepareStatement(sqlAuth)) {
                    ps.setInt(1, userId);
                    ps.setString(2, student.getUsernameOrEmail());
                    ps.setString(3, student.getPassword());
                    ps.executeUpdate();
                }

                // 3. Insert Student Profile
                try (PreparedStatement ps = conn.prepareStatement(sqlProfile, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, "STU-" + System.currentTimeMillis() % 100000);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) student.setId(keys.getInt(1));
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Student student) {
        String sql = "UPDATE users u " +
                "JOIN student_profiles sp ON u.id = sp.user_id " +
                "JOIN authentication a ON u.id = a.user_id " +
                "SET u.first_name = ?, u.last_name = ?, a.email = ?, a.password_hash = ? " +
                "WHERE sp.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getUsernameOrEmail());
            ps.setString(4, student.getPassword());
            ps.setInt(5, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE u FROM users u " +
                "JOIN student_profiles sp ON u.id = sp.user_id " +
                "WHERE sp.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}