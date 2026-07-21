package com.enrollment.dao;

import com.enrollment.model.Teacher;
import com.enrollment.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {

    public List<Teacher> findAll() {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT tp.id, u.first_name, u.last_name, a.email AS username_or_email, a.password_hash AS password " +
                "FROM teacher_profiles tp " +
                "JOIN users u ON tp.user_id = u.id " +
                "JOIN authentication a ON u.id = a.user_id " +
                "ORDER BY tp.id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Teacher(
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

    public Teacher findById(int id) {
        String sql = "SELECT tp.id, u.first_name, u.last_name, a.email AS username_or_email, a.password_hash AS password " +
                "FROM teacher_profiles tp " +
                "JOIN users u ON tp.user_id = u.id " +
                "JOIN authentication a ON u.id = a.user_id " +
                "WHERE tp.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Teacher(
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

    public Teacher findByUsernameOrEmail(String usernameOrEmail) {
        String sql = "SELECT tp.id, u.first_name, u.last_name, a.email AS username_or_email, a.password_hash AS password " +
                "FROM authentication a " +
                "JOIN users u ON a.user_id = u.id " +
                "JOIN teacher_profiles tp ON u.id = tp.user_id " +
                "WHERE a.email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usernameOrEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Teacher(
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

    public boolean insert(Teacher teacher) {
        String sqlUser = "INSERT INTO users (first_name, last_name, gender_id) VALUES (?, ?, ?)";
        String sqlAuth = "INSERT INTO authentication (user_id, email, password_hash) VALUES (?, ?, ?)";
        String sqlProfile = "INSERT INTO teacher_profiles (user_id, employee_number) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Insert User
                int userId = -1;
                try (PreparedStatement ps = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, teacher.getFirstName());
                    ps.setString(2, teacher.getLastName());
                    ps.setInt(3, 1);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) userId = keys.getInt(1);
                    }
                }

                // 2. Insert Auth
                try (PreparedStatement ps = conn.prepareStatement(sqlAuth)) {
                    ps.setInt(1, userId);
                    ps.setString(2, teacher.getUsernameOrEmail());
                    ps.setString(3, teacher.getPassword());
                    ps.executeUpdate();
                }

                // 3. Insert Teacher Profile
                try (PreparedStatement ps = conn.prepareStatement(sqlProfile, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, "EMP-" + System.currentTimeMillis() % 100000);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) teacher.setId(keys.getInt(1));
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

    public boolean update(Teacher teacher) {
        String sql = "UPDATE users u " +
                "JOIN teacher_profiles tp ON u.id = tp.user_id " +
                "JOIN authentication a ON u.id = a.user_id " +
                "SET u.first_name = ?, u.last_name = ?, a.email = ?, a.password_hash = ? " +
                "WHERE tp.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacher.getFirstName());
            ps.setString(2, teacher.getLastName());
            ps.setString(3, teacher.getUsernameOrEmail());
            ps.setString(4, teacher.getPassword());
            ps.setInt(5, teacher.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE u FROM users u " +
                "JOIN teacher_profiles tp ON u.id = tp.user_id " +
                "WHERE tp.id = ?";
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