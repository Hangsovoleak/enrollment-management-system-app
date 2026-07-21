package com.enrollment.dao;

import com.enrollment.model.Enrollment;
import com.enrollment.model.Student;
import com.enrollment.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public List<Enrollment> findAll() {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT e.id, e.student_id, cs.course_id " +
                "FROM enrollments e " +
                "JOIN course_sessions cs ON e.course_session_id = cs.id " +
                "ORDER BY e.id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Enrollment(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("course_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Student> findStudentsInCourse(int courseId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT sp.id, u.first_name, u.last_name, a.email AS username_or_email, a.password_hash AS password " +
                "FROM student_profiles sp " +
                "JOIN users u ON sp.user_id = u.id " +
                "JOIN authentication a ON u.id = a.user_id " +
                "JOIN enrollments e ON sp.id = e.student_id " +
                "JOIN course_sessions cs ON e.course_session_id = cs.id " +
                "WHERE cs.course_id = ? " +
                "ORDER BY sp.id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                            rs.getInt("id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("username_or_email"),
                            rs.getString("password")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(int studentId, int courseId) {
        // Maps courseId to the first available course_session_id for that course
        String sql = "INSERT INTO enrollments (student_id, course_session_id) " +
                "VALUES (?, (SELECT id FROM course_sessions WHERE course_id = ? LIMIT 1))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteByStudentAndCourse(int studentId, int courseId) {
        String sql = "DELETE e FROM enrollments e " +
                "JOIN course_sessions cs ON e.course_session_id = cs.id " +
                "WHERE e.student_id = ? AND cs.course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}