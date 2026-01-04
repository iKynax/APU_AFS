package com.afs.gui;

import com.afs.core.DataManager;
import com.afs.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboard extends JFrame {
    private Administrator admin;
    private JTabbedPane tabbedPane;

    public AdminDashboard(Administrator admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - " + admin.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        JLabel titleLabel = new JLabel(" System Administration", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new MainFrame().setVisible(true);
        });
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Users", createUserManagementPanel());
        tabbedPane.addTab("Supervision", createSupervisionPanel()); // NEW
        tabbedPane.addTab("Class Management", createClassPanel()); // MODIFIED
        tabbedPane.addTab("Grading System", createGradingSystemPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: USER MANAGEMENT (Keep existing logic)
    // ==========================================
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Username", "Name", "Role", "Email"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        loadUsersIntoTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Register New User");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> showRegisterUserDialog(model));
        deleteBtn.addActionListener(e -> deleteSelectedUser(table, model));
        refreshBtn.addActionListener(e -> loadUsersIntoTable(model));

        btnPanel.add(addBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadUsersIntoTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        for (String[] u : users) {
            if (u.length >= 9) model.addRow(new Object[]{u[0], u[1], u[3], u[8], u[5]});
        }
    }

    private void showRegisterUserDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog(this, "Register User", true);
        dialog.setLayout(new GridLayout(10, 2));
        dialog.setSize(400, 500);
        
        JTextField idF = new JTextField(); JTextField userF = new JTextField();
        JPasswordField passF = new JPasswordField(); JTextField nameF = new JTextField();
        JComboBox<String> genB = new JComboBox<>(new String[]{"Male", "Female"});
        JTextField mailF = new JTextField(); JTextField phF = new JTextField();
        JTextField ageF = new JTextField();
        JComboBox<String> roleB = new JComboBox<>(new String[]{"AcademicLeader", "Lecturer", "Student", "Administrator"});

        dialog.add(new JLabel("ID:")); dialog.add(idF);
        dialog.add(new JLabel("Username:")); dialog.add(userF);
        dialog.add(new JLabel("Password:")); dialog.add(passF);
        dialog.add(new JLabel("Name:")); dialog.add(nameF);
        dialog.add(new JLabel("Gender:")); dialog.add(genB);
        dialog.add(new JLabel("Email:")); dialog.add(mailF);
        dialog.add(new JLabel("Phone:")); dialog.add(phF);
        dialog.add(new JLabel("Age:")); dialog.add(ageF);
        dialog.add(new JLabel("Role:")); dialog.add(roleB);

        JButton save = new JButton("Save");
        save.addActionListener(e -> {
            String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,NONE",
                idF.getText(), userF.getText(), new String(passF.getPassword()), nameF.getText(),
                genB.getSelectedItem(), mailF.getText(), phF.getText(), ageF.getText(), roleB.getSelectedItem());
            DataManager.appendData(DataManager.USERS_FILE, line);
            loadUsersIntoTable(model);
            dialog.dispose();
        });
        dialog.add(save);
        dialog.setVisible(true);
    }

    private void deleteSelectedUser(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if(row != -1) {
            String uid = (String)model.getValueAt(row, 0);
            List<String[]> all = DataManager.readData(DataManager.USERS_FILE);
            List<String> keep = new ArrayList<>();
            for(String[] u : all) if(!u[0].equals(uid)) keep.add(String.join(",", u));
            DataManager.overwriteFile(DataManager.USERS_FILE, keep);
            loadUsersIntoTable(model);
        }
    }

    // ==========================================
    // TAB 2: SUPERVISION (NEW)
    // ==========================================
    private JPanel createSupervisionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Top: Selection
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Assign Lecturer to Academic Leader"));
        
        JComboBox<String> leaderBox = new JComboBox<>();
        JComboBox<String> lecturerBox = new JComboBox<>();
        loadRolesIntoBox(leaderBox, "AcademicLeader");
        loadRolesIntoBox(lecturerBox, "Lecturer");
        
        JButton assignBtn = new JButton("Assign Supervision");
        
        inputPanel.add(new JLabel("Select Academic Leader:")); inputPanel.add(leaderBox);
        inputPanel.add(new JLabel("Select Lecturer:")); inputPanel.add(lecturerBox);
        inputPanel.add(new JLabel("")); inputPanel.add(assignBtn);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        
        // Center: View Current Supervision
        DefaultTableModel model = new DefaultTableModel(new String[]{"Academic Leader", "Supervised Lecturer"}, 0);
        JTable table = new JTable(model);
        loadSupervision(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        assignBtn.addActionListener(e -> {
            String leader = (String) leaderBox.getSelectedItem();
            String lecturer = (String) lecturerBox.getSelectedItem();
            if (leader != null && lecturer != null) {
                String line = leader.split(":")[0] + "," + lecturer.split(":")[0];
                DataManager.appendData(DataManager.SUPERVISION_FILE, line);
                loadSupervision(model);
                JOptionPane.showMessageDialog(this, "Assigned Successfully!");
            }
        });
        
        return panel;
    }

    private void loadRolesIntoBox(JComboBox<String> box, String role) {
        box.removeAllItems();
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        for(String[] u : users) {
            if(u.length >= 9 && u[8].equals(role)) {
                box.addItem(u[0] + ": " + u[3]);
            }
        }
    }

    private void loadSupervision(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> sups = DataManager.readData(DataManager.SUPERVISION_FILE);
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        
        for(String[] s : sups) {
            if(s.length < 2) continue;
            String leaderName = getNameById(users, s[0]);
            String lectName = getNameById(users, s[1]);
            model.addRow(new Object[]{leaderName, lectName});
        }
    }

    private String getNameById(List<String[]> users, String id) {
        for(String[] u : users) if(u[0].equals(id)) return u[3] + " (" + u[0] + ")";
        return id;
    }

    // ==========================================
    // TAB 3: CLASS MANAGEMENT (Modified - No Modules)
    // ==========================================
    private JPanel createClassPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Create Classes for Modules"));

        DefaultTableModel classModel = new DefaultTableModel(new String[]{"Class Code", "Linked Module"}, 0);
        JTable classTable = new JTable(classModel);
        loadClasses(classModel);

        JPanel classInput = new JPanel(new GridLayout(3, 2));
        JTextField classCode = new JTextField();
        JComboBox<String> moduleBox = new JComboBox<>();
        loadModulesIntoBox(moduleBox);
        
        JButton addClassBtn = new JButton("Create Class");

        classInput.add(new JLabel("Class Code (e.g., CL-001):")); classInput.add(classCode);
        classInput.add(new JLabel("Select Module:")); classInput.add(moduleBox);
        classInput.add(new JLabel("")); classInput.add(addClassBtn);

        addClassBtn.addActionListener(e -> {
            if(!classCode.getText().isEmpty() && moduleBox.getSelectedItem() != null) {
                String modCode = ((String)moduleBox.getSelectedItem()).split(":")[0];
                DataManager.appendData(DataManager.CLASSES_FILE, classCode.getText() + "," + modCode);
                loadClasses(classModel);
                classCode.setText("");
            }
        });

        panel.add(new JScrollPane(classTable), BorderLayout.CENTER);
        panel.add(classInput, BorderLayout.SOUTH);
        return panel;
    }

    private void loadClasses(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> data = DataManager.readData(DataManager.CLASSES_FILE);
        for(String[] row : data) model.addRow(row);
    }
    
    private void loadModulesIntoBox(JComboBox<String> box) {
        box.removeAllItems();
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);
        for(String[] m : modules) if(m.length >= 2) box.addItem(m[0] + ": " + m[1]);
    }

    // ==========================================
    // TAB 4: GRADING SYSTEM (Keep)
    // ==========================================
    private JPanel createGradingSystemPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Grade", "Min Marks", "Max Marks"};
        DefaultTableModel gradeModel = new DefaultTableModel(cols, 0);
        JTable gradeTable = new JTable(gradeModel);
        loadGradingScale(gradeModel);

        JPanel inputPanel = new JPanel();
        JTextField gradeField = new JTextField(5);
        JTextField minField = new JTextField(5);
        JTextField maxField = new JTextField(5);
        JButton addGradeBtn = new JButton("Add");
        JButton saveBtn = new JButton("Save All");

        inputPanel.add(new JLabel("Grade:")); inputPanel.add(gradeField);
        inputPanel.add(new JLabel("Min:")); inputPanel.add(minField);
        inputPanel.add(new JLabel("Max:")); inputPanel.add(maxField);
        inputPanel.add(addGradeBtn);
        inputPanel.add(saveBtn);

        addGradeBtn.addActionListener(e -> gradeModel.addRow(new Object[]{gradeField.getText(), minField.getText(), maxField.getText()}));
        saveBtn.addActionListener(e -> {
            List<String> lines = new ArrayList<>();
            for(int i=0; i<gradeModel.getRowCount(); i++) 
                lines.add(gradeModel.getValueAt(i,0)+","+gradeModel.getValueAt(i,1)+","+gradeModel.getValueAt(i,2));
            DataManager.overwriteFile(DataManager.GRADING_SCALE_FILE, lines);
            JOptionPane.showMessageDialog(this, "Saved!");
        });

        panel.add(new JScrollPane(gradeTable), BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadGradingScale(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> data = DataManager.readData(DataManager.GRADING_SCALE_FILE);
        for(String[] row : data) model.addRow(row);
    }

    // ==========================================
    // TAB 5: PROFILE (View Only for Admin)
    // ==========================================
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("User ID: " + admin.getId()), gbc); gbc.gridy++;
        panel.add(new JLabel("Name: " + admin.getName()), gbc); gbc.gridy++;
        panel.add(new JLabel("Email: " + admin.getEmail()), gbc);
        return panel;
    }
}