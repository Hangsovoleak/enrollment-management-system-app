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
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class StudentDashboard extends JFrame {

    private final CourseDAO courseDAO = new CourseDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final TeacherDAO teacherDAO = new TeacherDAO();

    private DefaultTableModel catalogModel;

    // ---- Timetable grid state ----
    private JPanel timetablePanel;      // Container that holds the grid, rebuilt on refresh
    private JButton btnDrop;
    private Integer selectedCourseId = null;
    private JPanel selectedCard = null;

    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    private static final int[][] SLOTS = {
            {8, 10}, {10, 12}, {12, 14}, {14, 16}, {16, 18}
    };

    private static final Color CARD_BG = new Color(224, 231, 255);      // Light indigo
    private static final Color CARD_BG_SELECTED = new Color(199, 210, 254);
    private static final Color CARD_BORDER = new Color(129, 140, 248);
    private static final Color CARD_BORDER_SELECTED = new Color(79, 70, 229);
    private static final Color HEADER_BG = new Color(243, 244, 246);
    private static final Color GRID_LINE = new Color(229, 231, 235);

    public StudentDashboard() {
        setTitle("Enrollment Student Portal");
        setSize(1000, 600);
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
        lblWelcome.setForeground(Color.black);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setForeground(Color.black);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
        panel.setBackground(Color.white);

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
        btnRegister.setForeground(Color.black);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
                JOptionPane.showMessageDialog(this, "Unable to register. You may be already registered, or the course session is unavailable.", "Error / Conflict", JOptionPane.ERROR_MESSAGE);
            }
        });

        control.add(btnRegister);
        panel.add(control, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Builds the "My Class Timetable" tab as a weekly schedule matrix
     * (Day of Week rows x Time Slot columns) instead of a plain table.
     */
    private JPanel createRegisteredPanel(int studentId) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.white);

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        JLabel lblTitle = new JLabel("Class Weekly Schedule Timetable Matrix");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel lblSubtitle = new JLabel("Visual structured timeline scheduler");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubtitle.setForeground(new Color(107, 114, 128));
        titleBlock.add(lblTitle);
        titleBlock.add(lblSubtitle);
        panel.add(titleBlock, BorderLayout.NORTH);

        timetablePanel = new JPanel(new GridBagLayout());
        timetablePanel.setBackground(Color.white);

        JScrollPane scrollPane = new JScrollPane(timetablePanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(GRID_LINE));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel control = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        control.setOpaque(false);
        btnDrop = new JButton("Drop Selected Course");
        btnDrop.setBackground(new Color(239, 68, 68));
        btnDrop.setForeground(Color.black);
        btnDrop.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDrop.setFocusPainted(false);
        btnDrop.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDrop.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnDrop.setEnabled(false);

        btnDrop.addActionListener(e -> {
            if (selectedCourseId == null) {
                JOptionPane.showMessageDialog(this, "Click a course card in your timetable to select it first.", "Selection Check", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (enrollmentDAO.deleteByStudentAndCourse(studentId, selectedCourseId)) {
                JOptionPane.showMessageDialog(this, "You have been unenrolled successfully.", "Dropped", JOptionPane.INFORMATION_MESSAGE);
                selectedCourseId = null;
                selectedCard = null;
                btnDrop.setEnabled(false);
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
            String tName = t != null ? (t.getFirstName() + " " + t.getLastName()) : "Unassigned";
            String schedule = c.getScheduleTime() != null ? c.getScheduleTime() : "TBD";
            String room = c.getRoom() != null ? c.getRoom() : "TBD";

            catalogModel.addRow(new Object[]{c.getId(), c.getCourseName(), c.getDescription(), schedule, room, tName});
        }
    }

    private void loadRegistered(int studentId) {
        List<TimetableEntry> entries = new ArrayList<>();
        List<Enrollment> enrollments = enrollmentDAO.findAll();
        for (Enrollment e : enrollments) {
            if (e.getStudentId() == studentId) {
                Course c = courseDAO.findById(e.getCourseId());
                if (c != null) {
                    Teacher t = teacherDAO.findById(c.getTeacherId());
                    String tName = t != null ? (t.getFirstName() + " " + t.getLastName()) : "Unassigned";
                    TimetableEntry entry = parseSchedule(c.getScheduleTime());

                    if (entry == null) {
                        // Fallback entry if schedule string couldn't be parsed into the grid matrix
                        entry = new TimetableEntry();
                        entry.day = "Other";
                        entry.startHour = -1;
                        entry.endHour = -1;
                        entry.rawTime = c.getScheduleTime() != null ? c.getScheduleTime() : "TBD";
                    }

                    entry.courseId = c.getId();
                    entry.courseName = c.getCourseName();
                    entry.room = c.getRoom() != null ? c.getRoom() : "TBD";
                    entry.instructor = tName;
                    entries.add(entry);
                }
            }
        }
        buildTimetableGrid(entries);
    }

    /**
     * Parses strings like "Monday 09:00 - 11:00" into day/start/end.
     * Returns null if the format cannot be parsed.
     */
    private TimetableEntry parseSchedule(String scheduleTime) {
        if (scheduleTime == null || scheduleTime.trim().isEmpty()) return null;
        try {
            String s = scheduleTime.trim();
            int firstSpace = s.indexOf(' ');
            if (firstSpace < 0) return null;
            String day = s.substring(0, firstSpace).trim();
            String timePart = s.substring(firstSpace + 1).trim();
            String[] range = timePart.split("-");
            if (range.length != 2) return null;
            double start = parseHour(range[0].trim());
            double end = parseHour(range[1].trim());

            TimetableEntry entry = new TimetableEntry();
            entry.day = day;
            entry.startHour = start;
            entry.endHour = end;
            entry.rawTime = timePart;
            return entry;
        } catch (Exception ex) {
            return null;
        }
    }

    private double parseHour(String hhmm) {
        String[] parts = hhmm.split(":");
        int h = Integer.parseInt(parts[0].trim());
        int m = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;
        return h + (m / 60.0);
    }

    /**
     * Rebuilds the weekly grid: header row of time slots, then one row per
     * day of the week, with course cards placed in the matching slot cell.
     */
    private void buildTimetableGrid(List<TimetableEntry> entries) {
        timetablePanel.removeAll();
        selectedCourseId = null;
        selectedCard = null;
        if (btnDrop != null) btnDrop.setEnabled(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        int colWidth = 150;
        int rowHeight = 70;

        // Header row
        addGridCell(gbc, 0, 0, colWidth + 20, 36, "Day of Week", true, null);
        for (int i = 0; i < SLOTS.length; i++) {
            String label = String.format("%02d:00 - %02d:00", SLOTS[i][0], SLOTS[i][1]);
            addGridCell(gbc, i + 1, 0, colWidth, 36, label, true, null);
        }

        // Day rows
        for (int d = 0; d < DAYS.length; d++) {
            addGridCell(gbc, 0, d + 1, colWidth + 20, rowHeight, DAYS[d], true, null);
            for (int s = 0; s < SLOTS.length; s++) {
                TimetableEntry match = findEntry(entries, DAYS[d], SLOTS[s]);
                addGridCell(gbc, s + 1, d + 1, colWidth, rowHeight, null, false, match);
            }
        }

        timetablePanel.revalidate();
        timetablePanel.repaint();
    }

    private TimetableEntry findEntry(List<TimetableEntry> entries, String day, int[] slot) {
        for (TimetableEntry entry : entries) {
            if (entry.day != null && entry.day.equalsIgnoreCase(day) && entry.startHour >= slot[0] && entry.startHour < slot[1]) {
                return entry;
            }
        }
        return null;
    }

    private void addGridCell(GridBagConstraints gbc, int x, int y, int width, int height, String text, boolean isHeader, TimetableEntry entry) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 1;
        gbc.weighty = 0;

        JPanel cell = new JPanel(new BorderLayout());
        cell.setPreferredSize(new Dimension(width, height));
        cell.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, GRID_LINE));

        if (isHeader) {
            cell.setBackground(HEADER_BG);
            JLabel lbl = new JLabel(text);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setBorder(new EmptyBorder(8, 10, 8, 10));
            cell.add(lbl, BorderLayout.WEST);
        } else if (entry != null) {
            cell.setBackground(Color.WHITE);
            cell.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, GRID_LINE));
            cell.setLayout(new GridBagLayout());

            JPanel card = buildCourseCard(entry);
            GridBagConstraints cgbc = new GridBagConstraints();
            cgbc.insets = new Insets(6, 6, 6, 6);
            cgbc.fill = GridBagConstraints.BOTH;
            cgbc.weightx = 1;
            cgbc.weighty = 1;
            cell.add(card, cgbc);
        } else {
            cell.setBackground(Color.WHITE);
            JLabel dash = new JLabel("—", SwingConstants.CENTER);
            dash.setForeground(new Color(203, 213, 225));
            cell.add(dash, BorderLayout.CENTER);
        }

        timetablePanel.add(cell, gbc);
    }

    private JPanel buildCourseCard(TimetableEntry entry) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(6, 8, 6, 8)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblName = new JLabel("<html><b>" + entry.courseName + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblName.setForeground(new Color(55, 48, 163));

        JLabel lblDetail = new JLabel("Room " + entry.room + " | " + entry.rawTime);
        lblDetail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblDetail.setForeground(new Color(100, 116, 139));

        card.add(lblName);
        card.add(lblDetail);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectCard(card, entry.courseId);
            }
        });

        return card;
    }

    private void selectCard(JPanel card, int courseId) {
        if (selectedCard != null) {
            selectedCard.setBackground(CARD_BG);
            selectedCard.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(CARD_BORDER, 1, true),
                    new EmptyBorder(6, 8, 6, 8)));
        }
        card.setBackground(CARD_BG_SELECTED);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER_SELECTED, 2, true),
                new EmptyBorder(5, 7, 5, 7)));
        selectedCard = card;
        selectedCourseId = courseId;
        if (btnDrop != null) btnDrop.setEnabled(true);
    }

    /** Simple holder for a parsed timetable row. */
    private static class TimetableEntry {
        int courseId;
        String courseName;
        String room;
        String instructor;
        String day;
        double startHour;
        double endHour;
        String rawTime;
    }
}