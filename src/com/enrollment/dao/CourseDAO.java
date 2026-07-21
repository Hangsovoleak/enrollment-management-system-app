package com.enrollment.dao;

import com.enrollment.model.Course;
import com.enrollment.util.DBConnection;

import javax.swing.*;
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
            return false;
        }

        Connection conn = null;

        try {

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Insert into courses
            String sqlCourse =
                    "INSERT INTO courses(course_code, course_name, description) VALUES(?,?,?)";

            PreparedStatement ps = conn.prepareStatement(
                    sqlCourse,
                    Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, "CS-" + System.currentTimeMillis() % 10000);
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if (!rs.next()) {
                conn.rollback();
                return false;
            }

            int courseId = rs.getInt(1);

            // Parse schedule
            String[] part = course.getScheduleTime().split(" ");

            String day = part[0];

            String[] time = part[1].split("-");

            String start = time[0];

            String end = time[1];

            // Insert into course_sessions
            String sqlSession =
                    "INSERT INTO course_sessions(course_id, teacher_id, session_name, day_of_week, start_time, end_time, room) VALUES(?,?,?,?,?,?,?)";

            PreparedStatement ps2 = conn.prepareStatement(sqlSession);

            ps2.setInt(1, courseId);
            ps2.setInt(2, course.getTeacherId());
            ps2.setString(3, course.getCourseName());
            ps2.setString(4, day);
            ps2.setTime(5, Time.valueOf(start));
            ps2.setTime(6, Time.valueOf(end));
            ps2.setString(7, course.getRoom());

            ps2.executeUpdate();

            conn.commit();

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            try {
                if (conn != null)
                    conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        } finally {

            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
            }

        }

        return false;
    }
    public boolean update(Course course) {

        if (isDuplicateForUpdate(course)) {
            return false;
        }

        Connection conn = null;

        try {

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Update courses
            String sql1 =
                    "UPDATE courses SET course_name=?, description=? WHERE id=?";

            PreparedStatement ps1 = conn.prepareStatement(sql1);

            ps1.setString(1, course.getCourseName());
            ps1.setString(2, course.getDescription());
            ps1.setInt(3, course.getId());

            ps1.executeUpdate();

            // Parse schedule
            String[] part = course.getScheduleTime().split(" ");

            String day = part[0];

            String[] time = part[1].split("-");

            // Update course_sessions
            String sql2 =
                    "UPDATE course_sessions SET teacher_id=?, session_name=?, day_of_week=?, start_time=?, end_time=?, room=? WHERE course_id=?";

            PreparedStatement ps2 = conn.prepareStatement(sql2);

            ps2.setInt(1, course.getTeacherId());
            ps2.setString(2, course.getCourseName());
            ps2.setString(3, day);
            ps2.setTime(4, Time.valueOf(time[0]));
            ps2.setTime(5, Time.valueOf(time[1]));
            ps2.setString(6, course.getRoom());
            ps2.setInt(7, course.getId());

            ps2.executeUpdate();

            conn.commit();

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            try {
                if (conn != null)
                    conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        } finally {

            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
            }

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