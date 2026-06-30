package com.enrollment.view;

import com.enrollment.dao.CourseDAO;
import com.enrollment.dao.EnrollmentDAO;
import com.enrollment.dao.TeacherDAO;
import com.enrollment.model.Course;
import com.enrollment.model.Enrollment;
import com.enrollment.model.Teacher;
import com.enrollment.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JFrame {

    private final CourseDAO courseDAO = new CourseDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final TeacherDAO teacherDAO = new TeacherDAO();

    private DefaultTableModel catalogModel;
    private DefaultTableModel registeredModel;

    public StudentDashboard() {
        setTitle("Enrollment Student Portal");
        setSize(880, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        AuthService.SessionUser user = AuthService.getInstance().getCurrentUser();
        if (user == null) {
            dispose();
            return;
        }

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));

        // Top Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(79, 70, 229)); // Indigo theme for students
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblWelcome = new JLabel("Student Portal - Welcome, " + user.getFirstName() + " " + user.getLastName());
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblWelcome.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(15, 23, 42));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        btnLogout.addActionListener(e -> {
            AuthService.getInstance().logout();
            this.dispose();
            new LoginForm().setVisible(true);
        });

        header.add(lblWelcome, BorderLayout.WEST);
        header.add(btnLogout, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabs.addTab("Register for Classes", createCatalogPanel(user.getId()));
        tabs.addTab("My Class Timetable", createRegisteredPanel(user.getId()));

        mainPanel.add(tabs, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // Initial fetch
        refreshSchedules(user.getId());
    }

    private void refreshSchedules(int studentId) {
        loadCatalog();
        loadRegistered(studentId);
    }

    private JPanel createCatalogPanel(int studentId) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        String[] cols = {"ID", "Course Name", "Description", "Schedule Time", "Room", "Instructor"};
        catalogModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(catalogModel);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Control button bar
        JPanel control = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        control.setOpaque(false);
        JButton btnRegister = new JButton("Enroll in Selected Course");
        btnRegister.setBackground(new Color(16, 185, 129));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegister.setFocusPainted(false);
        btnRegister.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        btnRegister.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a course from the catalog.", "Selection Check", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int courseId = Integer.parseInt(catalogModel.getValueAt(row, 0).toString());
            if (enrollmentDAO.insert(studentId, courseId)) {
                JOptionPane.showMessageDialog(this, "Class registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshSchedules(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "Unable to register. You may be already registered, or have scheduled overlaps.", "Error / Conflict", JOptionPane.ERROR_MESSAGE);
            }
        });

        control.add(btnRegister);
        panel.add(control, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRegisteredPanel(int studentId) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        String[] cols = {"ID", "Course Registered", "Schedule Time", "Room", "Instructor"};
        registeredModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(registeredModel);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel control = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        control.setOpaque(false);
        JButton btnDrop = new JButton("Drop Selected Course");
        btnDrop.setBackground(new Color(239, 68, 68));
        btnDrop.setForeground(Color.WHITE);
        btnDrop.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDrop.setFocusPainted(false);
        btnDrop.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        btnDrop.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a course from your schedule to drop.", "Selection Check", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int courseId = Integer.parseInt(registeredModel.getValueAt(row, 0).toString());
            if (enrollmentDAO.deleteByStudentAndCourse(studentId, courseId)) {
                JOptionPane.showMessageDialog(this, "You have been unenrolled successfully.", "Dropped", JOptionPane.INFORMATION_MESSAGE);
                refreshSchedules(studentId);
            }
        });

        control.add(btnDrop);
        panel.add(control, BorderLayout.SOUTH);

        return panel;
    }

    private void loadCatalog() {
        catalogModel.setRowCount(0);
        List<Course> courses = courseDAO.findAll();
        for (Course c : courses) {
            Teacher t = teacherDAO.findById(c.getTeacherId());
            String tName = t != null ? (t.getFirstName() + " " + t.getLastName()) : "Unknown";
            catalogModel.addRow(new Object[]{c.getId(), c.getCourseName(), c.getDescription(), c.getScheduleTime(), c.getRoom(), tName});
        }
    }

    private void loadRegistered(int studentId) {
        registeredModel.setRowCount(0);
        List<Course> courses = courseDAO.findAll();
        List<Enrollment> enrollments = enrollmentDAO.findAll();
        for (Enrollment e : enrollments) {
            if (e.getStudentId() == studentId) {
                Course c = courseDAO.findById(e.getCourseId());
                if (c != null) {
                    Teacher t = teacherDAO.findById(c.getTeacherId());
                    String tName = t != null ? (t.getFirstName() + " " + t.getLastName()) : "Unknown";
                    registeredModel.addRow(new Object[]{c.getId(), c.getCourseName(), c.getScheduleTime(), c.getRoom(), tName});
                }
            }
        }
    }
}
