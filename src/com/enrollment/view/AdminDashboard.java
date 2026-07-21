package com.enrollment.view;

import com.enrollment.dao.CourseDAO;
import com.enrollment.dao.EnrollmentDAO;
import com.enrollment.dao.StudentDAO;
import com.enrollment.dao.TeacherDAO;
import com.enrollment.model.Course;
import com.enrollment.model.Enrollment;
import com.enrollment.model.Student;
import com.enrollment.model.Teacher;
import com.enrollment.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class AdminDashboard extends JFrame {

    private final StudentDAO studentDAO = new StudentDAO();
    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    // Tables models
    private DefaultTableModel studentModel;
    private DefaultTableModel teacherModel;
    private DefaultTableModel courseModel;
    private DefaultTableModel enrollmentModel;

    // Students Form fields
    private JTextField txtStudentId, txtStudentFirst, txtStudentLast, txtStudentUser, txtStudentPass;
    // Teachers Form fields
    private JTextField txtTeacherId, txtTeacherFirst, txtTeacherLast, txtTeacherUser, txtTeacherPass;
    // Courses Form fields
    private JTextField txtCourseId, txtCourseName, txtCourseDesc, txtCourseSchedule, txtCourseRoom;
    private JComboBox<Teacher> comboCourseTeacher;
    // Enrollment Fields
    private JComboBox<Student> comboEnrollStudent;
    private JComboBox<Course> comboEnrollCourse;

    public AdminDashboard() {
        setTitle("Enrollment Management System - Administrator Dashboard");
        setSize(960, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Core Layout Frame
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(new Color(241, 245, 249));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(15, 23, 42)); // Sleek dark theme bar
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("Enrollment Administrator Control Center");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(79, 70, 229)); // Rose action
        btnLogout.setForeground(Color.black);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            AuthService.getInstance().logout();
            this.dispose();
            new LoginForm().setVisible(true);
        });

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        mainContainer.add(headerPanel, BorderLayout.NORTH);

        // Core JTabbedPane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabbedPane.addTab("Manage Students", createStudentManagerPanel());
        tabbedPane.addTab("Manage Teachers", createTeacherManagerPanel());
        tabbedPane.addTab("Manage Courses & Scheduling", createCourseSchedulerPanel());
        tabbedPane.addTab("Enrollment Registrar", createEnrollmentRegistrarPanel());

        mainContainer.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainContainer);

        // Initial Data Loads
        refreshAllData();
    }

    private void refreshAllData() {
        loadStudents();
        loadTeachers();
        loadCourses();
        loadEnrollments();
    }

    // ==========================================
    // 1. STUDENTS MANAGER VIEW
    // ==========================================
    private JPanel createStudentManagerPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Left Table
        String[] cols = {"ID", "First Name", "Last Name", "Username/Email", "Password"};
        studentModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(studentModel);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtStudentId.setText(studentModel.getValueAt(row, 0).toString());
                    txtStudentFirst.setText(studentModel.getValueAt(row, 1).toString());
                    txtStudentLast.setText(studentModel.getValueAt(row, 2).toString());
                    txtStudentUser.setText(studentModel.getValueAt(row, 3).toString());
                    txtStudentPass.setText(studentModel.getValueAt(row, 4).toString());
                }
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Right details Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student Information Form"));
        form.setPreferredSize(new Dimension(300, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(5, 5, 5, 5); gbc.gridx = 0;

        txtStudentId = new JTextField(); txtStudentId.setEditable(false);
        txtStudentFirst = new JTextField();
        txtStudentLast = new JTextField();
        txtStudentUser = new JTextField();
        txtStudentPass = new JTextField();

        addFormField(form, "ID:", txtStudentId, gbc, 0);
        addFormField(form, "First Name:", txtStudentFirst, gbc, 1);
        addFormField(form, "Last Name:", txtStudentLast, gbc, 2);
        addFormField(form, "User/Email:", txtStudentUser, gbc, 3);
        addFormField(form, "Password:", txtStudentPass, gbc, 4);

        // Form Operations Panel
        JPanel actions = new JPanel(new GridLayout(2, 2, 5, 5));
        actions.setOpaque(false);
        JButton btnAdd = new JButton("Insert");
        JButton btnEdit = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> {
            Student s = new Student(0, txtStudentFirst.getText().trim(), txtStudentLast.getText().trim(), txtStudentUser.getText().trim(), txtStudentPass.getText());
            if (studentDAO.insert(s)) {
                JOptionPane.showMessageDialog(this, "Student registered successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                clearStudentForm();
            }
        });

        btnEdit.addActionListener(e -> {
            if (txtStudentId.getText().isEmpty()) return;
            Student s = new Student(Integer.parseInt(txtStudentId.getText()), txtStudentFirst.getText().trim(), txtStudentLast.getText().trim(), txtStudentUser.getText().trim(), txtStudentPass.getText());
            if (studentDAO.update(s)) {
                JOptionPane.showMessageDialog(this, "Student updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                clearStudentForm();
            }
        });

        btnDelete.addActionListener(e -> {
            if (txtStudentId.getText().isEmpty()) return;
            int id = Integer.parseInt(txtStudentId.getText());
            if (studentDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Student purged.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                clearStudentForm();
            }
        });

        btnClear.addActionListener(e -> clearStudentForm());

        actions.add(btnAdd); actions.add(btnEdit); actions.add(btnDelete); actions.add(btnClear);
        gbc.gridy = 5; gbc.gridwidth = 2; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTH;
        form.add(actions, gbc);

        panel.add(form, BorderLayout.EAST);
        return panel;
    }

    private void clearStudentForm() {
        txtStudentId.setText(""); txtStudentFirst.setText(""); txtStudentLast.setText(""); txtStudentUser.setText(""); txtStudentPass.setText("");
    }

    private void loadStudents() {
        studentModel.setRowCount(0);
        List<Student> students = studentDAO.findAll();
        if (comboEnrollStudent != null) {
            comboEnrollStudent.removeAllItems();
        }
        for (Student s : students) {
            studentModel.addRow(new Object[]{s.getId(), s.getFirstName(), s.getLastName(), s.getUsernameOrEmail(), s.getPassword()});
            if (comboEnrollStudent != null) comboEnrollStudent.addItem(s);
        }
    }

    // ==========================================
    // 2. TEACHERS MANAGER VIEW
    // ==========================================
    private JPanel createTeacherManagerPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        String[] cols = {"ID", "First Name", "Last Name", "Username/Email", "Password"};
        teacherModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(teacherModel);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtTeacherId.setText(teacherModel.getValueAt(row, 0).toString());
                    txtTeacherFirst.setText(teacherModel.getValueAt(row, 1).toString());
                    txtTeacherLast.setText(teacherModel.getValueAt(row, 2).toString());
                    txtTeacherUser.setText(teacherModel.getValueAt(row, 3).toString());
                    txtTeacherPass.setText(teacherModel.getValueAt(row, 4).toString());
                }
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Teacher Information Form"));
        form.setPreferredSize(new Dimension(300, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(5, 5, 5, 5); gbc.gridx = 0;

        txtTeacherId = new JTextField(); txtTeacherId.setEditable(false);
        txtTeacherFirst = new JTextField();
        txtTeacherLast = new JTextField();
        txtTeacherUser = new JTextField();
        txtTeacherPass = new JTextField();

        addFormField(form, "ID:", txtTeacherId, gbc, 0);
        addFormField(form, "First Name:", txtTeacherFirst, gbc, 1);
        addFormField(form, "Last Name:", txtTeacherLast, gbc, 2);
        addFormField(form, "User/Email:", txtTeacherUser, gbc, 3);
        addFormField(form, "Password:", txtTeacherPass, gbc, 4);

        JPanel actions = new JPanel(new GridLayout(2, 2, 5, 5));
        actions.setOpaque(false);
        JButton btnAdd = new JButton("Insert");
        JButton btnEdit = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> {
            Teacher t = new Teacher(0, txtTeacherFirst.getText().trim(), txtTeacherLast.getText().trim(), txtTeacherUser.getText().trim(), txtTeacherPass.getText());
            if (teacherDAO.insert(t)) {
                JOptionPane.showMessageDialog(this, "Teacher registered successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                clearTeacherForm();
            }
        });

        btnEdit.addActionListener(e -> {
            if (txtTeacherId.getText().isEmpty()) return;
            Teacher t = new Teacher(Integer.parseInt(txtTeacherId.getText()), txtTeacherFirst.getText().trim(), txtTeacherLast.getText().trim(), txtTeacherUser.getText().trim(), txtTeacherPass.getText());
            if (teacherDAO.update(t)) {
                JOptionPane.showMessageDialog(this, "Teacher updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                clearTeacherForm();
            }
        });

        btnDelete.addActionListener(e -> {
            if (txtTeacherId.getText().isEmpty()) return;
            int id = Integer.parseInt(txtTeacherId.getText());
            if (teacherDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Teacher purged.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                clearTeacherForm();
            }
        });

        btnClear.addActionListener(e -> clearTeacherForm());

        actions.add(btnAdd); actions.add(btnEdit); actions.add(btnDelete); actions.add(btnClear);
        gbc.gridy = 5; gbc.gridwidth = 2; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTH;
        form.add(actions, gbc);

        panel.add(form, BorderLayout.EAST);
        return panel;
    }

    private void clearTeacherForm() {
        txtTeacherId.setText(""); txtTeacherFirst.setText(""); txtTeacherLast.setText(""); txtTeacherUser.setText(""); txtTeacherPass.setText("");
    }

    private void loadTeachers() {
        teacherModel.setRowCount(0);
        List<Teacher> teachers = teacherDAO.findAll();
        if (comboCourseTeacher != null) {
            comboCourseTeacher.removeAllItems();
        }
        for (Teacher t : teachers) {
            teacherModel.addRow(new Object[]{t.getId(), t.getFirstName(), t.getLastName(), t.getUsernameOrEmail(), t.getPassword()});
            if (comboCourseTeacher != null) comboCourseTeacher.addItem(t);
        }
    }

    // ==========================================
    // 3. COURSES MANAGER & SCHEDULER VIEW
    // ==========================================
    private JPanel createCourseSchedulerPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        String[] cols = {"ID", "Course Name", "Description", "Schedule Time", "Room", "Instructor"};
        courseModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(courseModel);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtCourseId.setText(courseModel.getValueAt(row, 0).toString());
                    txtCourseName.setText(courseModel.getValueAt(row, 1).toString());
                    txtCourseDesc.setText(courseModel.getValueAt(row, 2).toString());
                    txtCourseSchedule.setText(courseModel.getValueAt(row, 3).toString());
                    txtCourseRoom.setText(courseModel.getValueAt(row, 4).toString());
                    // Select proper teacher combo
                    String instructor = courseModel.getValueAt(row, 5).toString();
                    for (int i = 0; i < comboCourseTeacher.getItemCount(); i++) {
                        if (comboCourseTeacher.getItemAt(i).toString().equals(instructor)) {
                            comboCourseTeacher.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Course & Scheduling Details"));
        form.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(5, 5, 5, 5); gbc.gridx = 0;

        txtCourseId = new JTextField(); txtCourseId.setEditable(false);
        txtCourseName = new JTextField();
        txtCourseDesc = new JTextField();
        txtCourseSchedule = new JTextField();
        txtCourseRoom = new JTextField();
        comboCourseTeacher = new JComboBox<>();

        addFormField(form, "Course ID:", txtCourseId, gbc, 0);
        addFormField(form, "Course Name:", txtCourseName, gbc, 1);
        addFormField(form, "Description:", txtCourseDesc, gbc, 2);
        addFormField(form, "Schedule Time:", txtCourseSchedule, gbc, 3);
        addFormField(form, "Room:", txtCourseRoom, gbc, 4);

        // Teacher select
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 1; gbc.weightx = 0.3;
        form.add(new JLabel("Instructor:"), gbc);
        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 0.7;
        form.add(comboCourseTeacher, gbc);

        // Operations
        JPanel actions = new JPanel(new GridLayout(2, 2, 5, 5));
        actions.setOpaque(false);
        JButton btnAdd = new JButton("Insert");
        JButton btnEdit = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> {

            Teacher t = (Teacher) comboCourseTeacher.getSelectedItem();

            if (t == null) {
                JOptionPane.showMessageDialog(this, "Please select an instructor.");
                return;
            }

            Course c = new Course(
                    0,
                    txtCourseName.getText().trim(),
                    txtCourseDesc.getText().trim(),
                    txtCourseSchedule.getText().trim(),
                    txtCourseRoom.getText().trim(),
                    t.getId()
            );

            boolean success = courseDAO.insert(c);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Course created successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                refreshAllData();
                clearCourseForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Cannot add course!\n\nThe same Schedule Time, Room and Instructor already exist.",
                        "Scheduling Conflict",
                        JOptionPane.WARNING_MESSAGE);

            }

        });

        btnEdit.addActionListener(e -> {

            if (txtCourseId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a course.");
                return;
            }

            Teacher t = (Teacher) comboCourseTeacher.getSelectedItem();

            if (t == null) {
                JOptionPane.showMessageDialog(this, "Please select an instructor.");
                return;
            }

            Course c = new Course(
                    Integer.parseInt(txtCourseId.getText()),
                    txtCourseName.getText().trim(),
                    txtCourseDesc.getText().trim(),
                    txtCourseSchedule.getText().trim(),
                    txtCourseRoom.getText().trim(),
                    t.getId()
            );

            boolean success = courseDAO.update(c);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Course updated successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                refreshAllData();
                clearCourseForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Cannot update course!\n\nThe same Schedule Time, Room and Instructor already exist.",
                        "Scheduling Conflict",
                        JOptionPane.WARNING_MESSAGE);

            }

        });

        btnDelete.addActionListener(e -> {
            if (txtCourseId.getText().isEmpty()) return;
            int id = Integer.parseInt(txtCourseId.getText());
            if (courseDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Course deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                clearCourseForm();
            }
        });

        btnClear.addActionListener(e -> clearCourseForm());

        actions.add(btnAdd); actions.add(btnEdit); actions.add(btnDelete); actions.add(btnClear);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(15, 5, 5, 5);
        form.add(actions, gbc);

        panel.add(form, BorderLayout.EAST);
        return panel;
    }

    private void clearCourseForm() {
        txtCourseId.setText(""); txtCourseName.setText(""); txtCourseDesc.setText(""); txtCourseSchedule.setText(""); txtCourseRoom.setText("");
        if (comboCourseTeacher.getItemCount() > 0) comboCourseTeacher.setSelectedIndex(0);
    }

    private void loadCourses() {
        courseModel.setRowCount(0);
        List<Course> courses = courseDAO.findAll();
        if (comboEnrollCourse != null) {
            comboEnrollCourse.removeAllItems();
        }
        for (Course c : courses) {
            Teacher instructor = teacherDAO.findById(c.getTeacherId());
            String instructorName = instructor != null ? (instructor.getFirstName() + " " + instructor.getLastName()) : "Unknown";
            courseModel.addRow(new Object[]{c.getId(), c.getCourseName(), c.getDescription(), c.getScheduleTime(), c.getRoom(), instructorName});
            if (comboEnrollCourse != null) comboEnrollCourse.addItem(c);
        }
    }

    // ==========================================
    // 4. ENROLLMENT REGISTRAR PANEL
    // ==========================================
    private JPanel createEnrollmentRegistrarPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        String[] cols = {"Enrollment ID", "Student Name", "Course Registered", "Schedule Time", "Room"};
        enrollmentModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(enrollmentModel);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Sidebar Actions
        JPanel sidebar = new JPanel(new GridBagLayout());
        sidebar.setBorder(BorderFactory.createTitledBorder("Registrar Operations"));
        sidebar.setPreferredSize(new Dimension(300, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8, 5, 8, 5); gbc.gridx = 0;

        comboEnrollStudent = new JComboBox<>();
        comboEnrollCourse = new JComboBox<>();

        gbc.gridy = 0; gbc.weightx = 0.3;
        sidebar.add(new JLabel("Student:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        sidebar.add(comboEnrollStudent, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        sidebar.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        sidebar.add(comboEnrollCourse, gbc);

        JButton btnEnroll = new JButton("Enroll Student");
        btnEnroll.setBackground(new Color(16, 185, 129));
        btnEnroll.setForeground(Color.black);
        btnEnroll.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEnroll.setFocusPainted(false);
        btnEnroll.addActionListener(e -> {
            Student s = (Student) comboEnrollStudent.getSelectedItem();
            Course c = (Course) comboEnrollCourse.getSelectedItem();
            if (s == null || c == null) return;

            if (enrollmentDAO.insert(s.getId(), c.getId())) {
                JOptionPane.showMessageDialog(this, "Student enrolled successfully.", "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to enroll. Verify student is not already taking this course.", "Conflict / Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnDrop = new JButton("Drop Selected Registration");
        btnDrop.setBackground(new Color(239, 68, 68));
        btnDrop.setForeground(Color.black);
        btnDrop.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDrop.setFocusPainted(false);
        btnDrop.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a registration record from the table to drop.", "Selection Check", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = Integer.parseInt(enrollmentModel.getValueAt(row, 0).toString());
            if (enrollmentDAO.delete(id)) {
                JOptionPane.showMessageDialog(this, "Enrollment registration deleted.", "Purged", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            }
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTH;
        JPanel btns = new JPanel(new GridLayout(2, 1, 8, 8));
        btns.setOpaque(false);
        btns.add(btnEnroll); btns.add(btnDrop);
        sidebar.add(btns, gbc);

        panel.add(sidebar, BorderLayout.EAST);
        return panel;
    }

    private void loadEnrollments() {
        enrollmentModel.setRowCount(0);
        List<Enrollment> enrollments = enrollmentDAO.findAll();
        for (Enrollment e : enrollments) {
            Student s = studentDAO.findById(e.getStudentId());
            Course c = courseDAO.findById(e.getCourseId());
            if (s != null && c != null) {
                enrollmentModel.addRow(new Object[]{
                        e.getId(),
                        s.getFirstName() + " " + s.getLastName(),
                        c.getCourseName(),
                        c.getScheduleTime(),
                        c.getRoom()
                });
            }
        }
    }

    private void addFormField(JPanel form, String label, JTextField txt, GridBagConstraints gbc, int y) {
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; gbc.weightx = 0.3;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(txt, gbc);
    }
}