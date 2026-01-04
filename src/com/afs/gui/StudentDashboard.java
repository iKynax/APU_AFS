package com.afs.gui;

import com.afs.core.DataManager;
import com.afs.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StudentDashboard extends JFrame {
    private Student student;
    private JTabbedPane tabbedPane;
    private static final String COMMENTS_FILE = "APU_AFS/data/comments.txt";

    public StudentDashboard(Student student) {
        this.student = student;
        setTitle("Student Dashboard - " + student.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(255, 140, 0)); // Dark Orange
        JLabel titleLabel = new JLabel(" Student Portal", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> { dispose(); new MainFrame().setVisible(true); });
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Register for Classes", createRegistrationPanel());
        tabbedPane.addTab("My Results", createResultsPanel());
        tabbedPane.addTab("Feedback to Lecturer", createFeedbackPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: CLASS REGISTRATION
    // ==========================================
    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Available Classes Table
        DefaultTableModel model = new DefaultTableModel(new String[]{"Class Code", "Module Code", "Status"}, 0);
        JTable table = new JTable(model);
        loadClasses(model);
        
        JButton registerBtn = new JButton("Register for Selected Class");
        registerBtn.setFont(new Font("Arial", Font.BOLD, 14));
        
        registerBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a class.");
                return;
            }
            
            String classCode = (String) model.getValueAt(row, 0);
            String status = (String) model.getValueAt(row, 2);
            
            if (status.equals("Enrolled")) {
                JOptionPane.showMessageDialog(this, "You are already enrolled in this class.");
                return;
            }
            
            registerStudentToClass(classCode);
            loadClasses(model); // Refresh
            JOptionPane.showMessageDialog(this, "Successfully registered for " + classCode);
        });
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(registerBtn, BorderLayout.SOUTH);
        return panel;
    }

    private void loadClasses(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> classes = DataManager.readData(DataManager.CLASSES_FILE);
        List<String> myClasses = student.getEnrolledClassIDs();
        
        for (String[] c : classes) {
            if (c.length >= 2) {
                String status = myClasses.contains(c[0]) ? "Enrolled" : "Available";
                model.addRow(new Object[]{c[0], c[1], status});
            }
        }
    }

    private void registerStudentToClass(String classCode) {
        List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
        List<String> newLines = new ArrayList<>();
        
        for (String[] u : allUsers) {
            if (u[0].equals(student.getId())) {
                // Update object
                List<String> currentClasses = student.getEnrolledClassIDs();
                if (!currentClasses.contains(classCode)) {
                    currentClasses.add(classCode);
                    student.setEnrolledClassIDs(currentClasses);
                }
                
                // Update File Line
                String classString = String.join(";", currentClasses);
                List<String> parts = new ArrayList<>(Arrays.asList(u));
                if (parts.size() <= 9) parts.add(classString);
                else parts.set(9, classString);
                
                newLines.add(String.join(",", parts));
            } else {
                newLines.add(String.join(",", u));
            }
        }
        DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
    }

    // ==========================================
    // TAB 2: MY RESULTS
    // ==========================================
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        DefaultTableModel model = new DefaultTableModel(new String[]{"Module", "Assessment", "Marks", "Grade", "Feedback"}, 0);
        JTable table = new JTable(model);
        loadResults(model);
        
        JButton refreshBtn = new JButton("Refresh Results");
        refreshBtn.addActionListener(e -> loadResults(model));
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        return panel;
    }

    private void loadResults(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> results = DataManager.readData(DataManager.RESULTS_FILE);
        // Format: StudentID,ModuleID,Assessment,Marks,Grade,Feedback
        
        for (String[] r : results) {
            if (r.length >= 6 && r[0].equals(student.getId())) {
                model.addRow(new Object[]{r[1], r[2], r[3], r[4], r[5]});
            }
        }
    }

    // ==========================================
    // TAB 3: FEEDBACK TO LECTURER
    // ==========================================
    private JPanel createFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Form
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JComboBox<String> lecturerBox = new JComboBox<>();
        loadLecturers(lecturerBox);
        
        JTextArea commentArea = new JTextArea(5, 20);
        commentArea.setLineWrap(true);
        
        JButton sendBtn = new JButton("Send Comment");
        
        formPanel.add(new JLabel("Select Lecturer:"));
        formPanel.add(lecturerBox);
        formPanel.add(new JLabel("Your Comment:"));
        formPanel.add(new JScrollPane(commentArea));
        formPanel.add(new JLabel(""));
        formPanel.add(sendBtn);
        
        sendBtn.addActionListener(e -> {
            String selectedLecturer = (String) lecturerBox.getSelectedItem();
            String comment = commentArea.getText();
            
            if (selectedLecturer != null && !comment.isEmpty()) {
                String lectId = selectedLecturer.split(":")[0];
                // Format: LecturerID,StudentID,Comment
                String line = lectId + "," + student.getId() + "," + comment;
                DataManager.appendData(COMMENTS_FILE, line);
                JOptionPane.showMessageDialog(this, "Comment sent successfully!");
                commentArea.setText("");
            }
        });
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        // View History (Optional)
        JTextArea historyArea = new JTextArea("Your Sent Comments:\n\n");
        historyArea.setEditable(false);
        loadCommentHistory(historyArea);
        panel.add(new JScrollPane(historyArea), BorderLayout.CENTER);
        
        return panel;
    }

    private void loadLecturers(JComboBox<String> box) {
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        for (String[] u : users) {
            if (u.length >= 9 && u[8].equals("Lecturer")) {
                box.addItem(u[0] + ": " + u[3]);
            }
        }
    }
    
    private void loadCommentHistory(JTextArea area) {
        List<String[]> comments = DataManager.readData(COMMENTS_FILE);
        for(String[] c : comments) {
            if(c.length >= 3 && c[1].equals(student.getId())) {
                area.append("To " + c[0] + ": " + c[2] + "\n");
            }
        }
    }

    // ==========================================
    // TAB 4: PROFILE (Editable)
    // ==========================================
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        
        JTextField nameF = new JTextField(student.getName());
        JTextField emailF = new JTextField(student.getEmail());
        JTextField phoneF = new JTextField(student.getPhone());
        
        panel.add(new JLabel("Name:")); panel.add(nameF);
        panel.add(new JLabel("Email:")); panel.add(emailF);
        panel.add(new JLabel("Phone:")); panel.add(phoneF);
        panel.add(new JLabel("")); 
        
        JButton updateBtn = new JButton("Update Profile");
        updateBtn.addActionListener(e -> {
            student.setName(nameF.getText());
            student.setEmail(emailF.getText());
            student.setPhone(phoneF.getText());
            
            List<String[]> all = DataManager.readData(DataManager.USERS_FILE);
            List<String> newLines = new ArrayList<>();
            for(String[] u : all) {
                if(u[0].equals(student.getId())) {
                    u[3] = student.getName();
                    u[5] = student.getEmail();
                    u[6] = student.getPhone();
                    newLines.add(String.join(",", u));
                } else {
                    newLines.add(String.join(",", u));
                }
            }
            DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
            JOptionPane.showMessageDialog(this, "Profile Updated!");
        });
        
        panel.add(updateBtn);
        return panel;
    }
}