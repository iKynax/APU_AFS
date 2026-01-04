package com.afs.gui;

import com.afs.core.DataManager;
import com.afs.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LecturerDashboard extends JFrame {
    private Lecturer lecturer;
    private JTabbedPane tabbedPane;

    public LecturerDashboard(Lecturer lecturer) {
        this.lecturer = lecturer;
        setTitle("Lecturer Dashboard - " + lecturer.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        JLabel titleLabel = new JLabel(" Lecturer Portal", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> { dispose(); new MainFrame().setVisible(true); });
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Design Assessments", createAssessmentPanel());
        tabbedPane.addTab("Grading & Feedback", createGradingPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: DESIGN ASSESSMENTS
    // ==========================================
    private JPanel createAssessmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Table to show existing assessments
        DefaultTableModel model = new DefaultTableModel(new String[]{"Module", "Assessment Name", "Max Marks"}, 0);
        JTable table = new JTable(model);
        loadAssessments(model);
        
        // Input Form
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Create New Assessment"));
        
        JComboBox<String> moduleBox = new JComboBox<>();
        for(String mod : lecturer.getAssignedModuleIDs()) moduleBox.addItem(mod);
        
        JTextField nameField = new JTextField();
        JTextField marksField = new JTextField();
        JButton createBtn = new JButton("Create Assessment");
        
        inputPanel.add(new JLabel("Select Module:")); inputPanel.add(moduleBox);
        inputPanel.add(new JLabel("Assessment Name:")); inputPanel.add(nameField);
        inputPanel.add(new JLabel("Max Marks:")); inputPanel.add(marksField);
        inputPanel.add(new JLabel("")); inputPanel.add(createBtn);
        
        createBtn.addActionListener(e -> {
            if(nameField.getText().isEmpty() || marksField.getText().isEmpty()) return;
            
            String line = moduleBox.getSelectedItem() + "," + nameField.getText() + "," + marksField.getText();
            DataManager.appendData(DataManager.ASSESSMENTS_FILE, line);
            loadAssessments(model);
            JOptionPane.showMessageDialog(this, "Assessment Created!");
            nameField.setText(""); marksField.setText("");
        });
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadAssessments(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> data = DataManager.readData(DataManager.ASSESSMENTS_FILE);
        List<String> myModules = lecturer.getAssignedModuleIDs();
        
        for(String[] row : data) {
            if(row.length >= 3 && myModules.contains(row[0])) {
                model.addRow(row);
            }
        }
    }

    // ==========================================
    // TAB 2: GRADING & FEEDBACK
    // ==========================================
    private JPanel createGradingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Top Selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> moduleBox = new JComboBox<>();
        JComboBox<String> assessBox = new JComboBox<>();
        JButton loadBtn = new JButton("Load Students");
        
        for(String mod : lecturer.getAssignedModuleIDs()) moduleBox.addItem(mod);
        
        moduleBox.addActionListener(e -> loadAssessmentsForModule((String)moduleBox.getSelectedItem(), assessBox));
        
        topPanel.add(new JLabel("Module:")); topPanel.add(moduleBox);
        topPanel.add(new JLabel("Assessment:")); topPanel.add(assessBox);
        topPanel.add(loadBtn);
        panel.add(topPanel, BorderLayout.NORTH);
        
        // Student Table
        DefaultTableModel model = new DefaultTableModel(new String[]{"Student ID", "Name", "Current Marks", "Grade", "Feedback"}, 0);
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Grading Form
        JPanel gradePanel = new JPanel(new GridLayout(3, 2));
        JTextField marksField = new JTextField();
        JTextField feedbackField = new JTextField();
        JButton submitBtn = new JButton("Submit Grade");
        
        gradePanel.add(new JLabel("Marks:")); gradePanel.add(marksField);
        gradePanel.add(new JLabel("Feedback:")); gradePanel.add(feedbackField);
        gradePanel.add(new JLabel("")); gradePanel.add(submitBtn);
        panel.add(gradePanel, BorderLayout.SOUTH);
        
        // Actions
        loadBtn.addActionListener(e -> loadStudentsForGrading(model, (String)moduleBox.getSelectedItem(), (String)assessBox.getSelectedItem()));
        
        submitBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
            
            String studentId = (String) model.getValueAt(row, 0);
            String modId = (String) moduleBox.getSelectedItem();
            String assessId = (String) assessBox.getSelectedItem();
            String marks = marksField.getText();
            String feedback = feedbackField.getText();
            
            if(marks.isEmpty()) return;
            
            String grade = calculateGrade(Double.parseDouble(marks));
            
            // Save Result: StudentID,ModuleID,Assessment,Marks,Grade,Feedback
            String resultLine = studentId + "," + modId + "," + assessId + "," + marks + "," + grade + "," + feedback;
            DataManager.appendData(DataManager.RESULTS_FILE, resultLine);
            
            // Refresh Table
            loadStudentsForGrading(model, modId, assessId);
            JOptionPane.showMessageDialog(this, "Grade Submitted!");
        });
        
        return panel;
    }

    private void loadAssessmentsForModule(String module, JComboBox<String> box) {
        box.removeAllItems();
        List<String[]> data = DataManager.readData(DataManager.ASSESSMENTS_FILE);
        for(String[] row : data) {
            if(row.length >= 2 && row[0].equals(module)) {
                box.addItem(row[1]);
            }
        }
    }

    private void loadStudentsForGrading(DefaultTableModel model, String module, String assessment) {
        model.setRowCount(0);
        if(module == null) return;

        // 1. Find Classes linked to this Module
        List<String> linkedClasses = new ArrayList<>();
        List<String[]> classes = DataManager.readData(DataManager.CLASSES_FILE);
        for(String[] c : classes) {
            if(c.length >= 2 && c[1].equals(module)) linkedClasses.add(c[0]);
        }

        // 2. Find Students in those Classes
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        List<String[]> results = DataManager.readData(DataManager.RESULTS_FILE);

        for(String[] u : users) {
            if(u.length >= 10 && u[8].equals("Student")) {
                String enrolled = u[9]; // Class list
                boolean isEnrolled = false;
                for(String cls : linkedClasses) {
                    if(enrolled.contains(cls)) { isEnrolled = true; break; }
                }
                
                if(isEnrolled) {
                    // Check if already graded
                    String currentMarks = "-", currentGrade = "-", currentFeedback = "-";
                    for(String[] r : results) {
                        if(r.length >= 6 && r[0].equals(u[0]) && r[1].equals(module) && r[2].equals(assessment)) {
                            currentMarks = r[3];
                            currentGrade = r[4];
                            currentFeedback = r[5];
                        }
                    }
                    model.addRow(new Object[]{u[0], u[3], currentMarks, currentGrade, currentFeedback});
                }
            }
        }
    }

    private String calculateGrade(double marks) {
        List<String[]> scale = DataManager.readData(DataManager.GRADING_SCALE_FILE);
        for(String[] s : scale) {
            if(s.length >= 3) {
                double min = Double.parseDouble(s[1]);
                double max = Double.parseDouble(s[2]);
                if(marks >= min && marks <= max) return s[0];
            }
        }
        return "N/A";
    }

    // ==========================================
    // TAB 3: PROFILE (Editable)
    // ==========================================
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        
        JTextField nameF = new JTextField(lecturer.getName());
        JTextField emailF = new JTextField(lecturer.getEmail());
        JTextField phoneF = new JTextField(lecturer.getPhone());
        
        panel.add(new JLabel("Name:")); panel.add(nameF);
        panel.add(new JLabel("Email:")); panel.add(emailF);
        panel.add(new JLabel("Phone:")); panel.add(phoneF);
        panel.add(new JLabel("")); 
        
        JButton updateBtn = new JButton("Update Profile");
        updateBtn.addActionListener(e -> {
            lecturer.setName(nameF.getText());
            lecturer.setEmail(emailF.getText());
            lecturer.setPhone(phoneF.getText());
            
            List<String[]> all = DataManager.readData(DataManager.USERS_FILE);
            List<String> newLines = new ArrayList<>();
            for(String[] u : all) {
                if(u[0].equals(lecturer.getId())) {
                    u[3] = lecturer.getName();
                    u[5] = lecturer.getEmail();
                    u[6] = lecturer.getPhone();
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