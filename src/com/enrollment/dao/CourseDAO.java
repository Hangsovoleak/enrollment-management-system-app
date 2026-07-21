package com.enrollment.dao;

import com.enrollment.model.Course;
import com.enrollment.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public List<Course> findAll() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.id, c.course_name, c.description, " +
                "CONCAT(cs.day_of_week, ' ', cs.start_time, '-', cs.end_time) AS schedule_time, " +
                "cs.room, cs.teacher_id " +
                "FROM courses c " +
                "LEFT JOIN course_sessions cs ON c.id = cs.course_id " +
                "ORDER BY c.id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Course(
                        rs.getInt("id"),
                        rs.getString("course_name"),
                        rs.getString("description"),
                        rs.getString("schedule_time"),
                        rs.getString("room"),
                        rs.getInt("teacher_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Course findById(int id) {
        String sql = "SELECT c.id, c.course_name, c.description, " +
                "CONCAT(cs.day_of_week, ' ', cs.start_time, '-', cs.end_time) AS schedule_time, " +
                "cs.room, cs.teacher_id " +
                "FROM courses c " +
                "LEFT JOIN course_sessions cs ON c.id = cs.course_id " +
                "WHERE c.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Course(
                            rs.getInt("id"),
                            rs.getString("course_name"),
                            rs.getString("description"),
                            rs.getString("schedule_time"),
                            rs.getString("room"),
                            rs.getInt("teacher_id")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Course> findByTeacherId(int teacherId) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.id, c.course_name, c.description, " +
                "CONCAT(cs.day_of_week, ' ', cs.start_time, '-', cs.end_time) AS schedule_time, " +
                "cs.room, cs.teacher_id " +
                "FROM courses c " +
                "INNER JOIN course_sessions cs ON c.id = cs.course_id " +
                "WHERE cs.teacher_id = ? " +
                "ORDER BY c.id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Course(
                            rs.getInt("id"),
                            rs.getString("course_name"),
                            rs.getString("description"),
                            rs.getString("schedule_time"),
                            rs.getString("room"),
                            rs.getInt("teacher_id")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    private boolean isDuplicate(Course course) {

        if (course.getScheduleTime() == null || course.getScheduleTime().isEmpty()) {
            return false;
        }

        String[] parts = course.getScheduleTime().split(" ");

        if (parts.length != 2)
            return false;

        String day = parts[0];

        String[] times = parts[1].split("-");

        if (times.length != 2)
            return false;

        String sql = """
        SELECT COUNT(*)
        FROM course_sessions
        WHERE day_of_week = ?
        AND start_time = ?
        AND end_time = ?
        AND room = ?
        AND teacher_id = ?
    """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, day);
            ps.setString(2, times[0]);
            ps.setString(3, times[1]);
            ps.setString(4, course.getRoom());
            ps.setInt(5, course.getTeacherId());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean isDuplicateForUpdate(Course course) {

        if (course.getScheduleTime() == null || course.getScheduleTime().isEmpty()) {
            return false;
        }

        String[] parts = course.getScheduleTime().split(" ");

        if (parts.length != 2)
            return false;

        String day = parts[0];

        String[] times = parts[1].split("-");

        if (times.length != 2)
            return false;

        String sql = """
        SELECT COUNT(*)
        FROM course_sessions
        WHERE day_of_week = ?
        AND start_time = ?
        AND end_time = ?
        AND room = ?
        AND teacher_id = ?
        AND course_id <> ?
    """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, day);
            ps.setString(2, times[0]);
            ps.setString(3, times[1]);
            ps.setString(4, course.getRoom());
            ps.setInt(5, course.getTeacherId());
            ps.setInt(6, course.getId());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean insert(Course course) {

        if (isDuplicate(course)) {
            System.out.println("Duplicate schedule found.");
            return false;
        }

        String sql = "INSERT INTO courses (course_code, course_name, description) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "CS-" + System.currentTimeMillis() % 10000);
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());

            int affected = ps.executeUpdate();

            if (affected > 0) {

                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    course.setId(rs.getInt(1));
                }

                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean update(Course course) {

        if (isDuplicateForUpdate(course)) {
            System.out.println("Duplicate schedule found.");
            return false;
        }

        String sql = "UPDATE courses SET course_name=?, description=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getCourseName());
            ps.setString(2, course.getDescription());
            ps.setInt(3, course.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
    public boolean delete(int id) {

        String sql = "DELETE FROM courses WHERE id = ?";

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