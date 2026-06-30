package com.enrollment.view;

import com.enrollment.dao.CourseDAO;
import com.enrollment.dao.EnrollmentDAO;
import com.enrollment.model.Course;
import com.enrollment.model.Student;
import com.enrollment.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TeacherDashboard extends JFrame {

    private final CourseDAO courseDAO = new CourseDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    private DefaultTableModel scheduleModel;
    private DefaultTableModel rosterModel;
    private JComboBox<Course> comboCourses;

    public TeacherDashboard() {
        setTitle("Enrollment Faculty Workspace");
        setSize(920, 560);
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
        header.setBackground(new Color(4, 120, 87)); // Emerald theme for faculty
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblWelcome = new JLabel("Faculty Workspace - Welcome, Professor " + user.getFirstName() + " " + user.getLastName());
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

        // Split panes Layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(460);
        splitPane.setResizeWeight(0.5);

        // Left assigned schedules
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(new JLabel("Your Scheduled Course Load:", JLabel.LEFT), BorderLayout.NORTH);

        String[] colsLeft = {"Course Name", "Schedule Time", "Room Code"};
        scheduleModel = new DefaultTableModel(colsLeft, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableLeft = new JTable(scheduleModel);
        tableLeft.setRowHeight(24);
        leftPanel.add(new JScrollPane(tableLeft), BorderLayout.CENTER);

        // Right Roster details
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        rightPanel.setBackground(new Color(248, 250, 252));

        JPanel rightHeader = new JPanel(new GridLayout(2, 1, 4, 4));
        rightHeader.setOpaque(false);
        rightHeader.add(new JLabel("Roster Inquiry Look-up:"));
        comboCourses = new JComboBox<>();
        comboCourses.addActionListener(e -> updateRosterTable());
        rightHeader.add(comboCourses);
        rightPanel.add(rightHeader, BorderLayout.NORTH);

        String[] colsRight = {"Student ID", "First Name", "Last Name", "Username/Email"};
        rosterModel = new DefaultTableModel(colsRight, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableRight = new JTable(rosterModel);
        tableRight.setRowHeight(24);
        rightPanel.add(new JScrollPane(tableRight), BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // Load courses & initial table
        loadTeachingLoad(user.getId());
    }

    private void loadTeachingLoad(int teacherId) {
        scheduleModel.setRowCount(0);
        comboCourses.removeAllItems();
        List<Course> courses = courseDAO.findByTeacherId(teacherId);
        for (Course c : courses) {
            scheduleModel.addRow(new Object[]{c.getCourseName(), c.getScheduleTime(), c.getRoom()});
            comboCourses.addItem(c);
        }
        if (comboCourses.getItemCount() > 0) {
            comboCourses.setSelectedIndex(0);
        }
    }

    private void updateRosterTable() {
        rosterModel.setRowCount(0);
        Course selected = (Course) comboCourses.getSelectedItem();
        if (selected == null) return;

        List<Student> students = enrollmentDAO.findStudentsInCourse(selected.getId());
        for (Student s : students) {
            rosterModel.addRow(new Object[]{s.getId(), s.getFirstName(), s.getLastName(), s.getUsernameOrEmail()});
        }
    }
}
