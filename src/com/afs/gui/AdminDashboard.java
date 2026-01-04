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
        tabbedPane.addTab("Modules & Classes", createModuleClassPanel());
        tabbedPane.addTab("Grading System", createGradingSystemPanel());
        tabbedPane.addTab("My Profile", createProfilePanel()); // Added Profile Tab

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: USER MANAGEMENT
    // ==========================================
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Table
        String[] columns = {"ID", "Username", "Name", "Role", "Email"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        loadUsersIntoTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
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
            if (u.length >= 9) {
                // ID, Username, Password, Name, Gender, Email, Phone, Age, Role
                model.addRow(new Object[]{u[0], u[1], u[3], u[8], u[5]});
            }
        }
    }

    private void showRegisterUserDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog(this, "Register User", true);
        dialog.setLayout(new GridLayout(10, 2, 10, 10)); // Increased rows
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JTextField idField = new JTextField();
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField nameField = new JTextField();
        String[] genders = {"Male", "Female"};
        JComboBox<String> genderBox = new JComboBox<>(genders);
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField ageField = new JTextField();
        String[] roles = {"AcademicLeader", "Lecturer", "Student", "Administrator"};
        JComboBox<String> roleBox = new JComboBox<>(roles);

        dialog.add(new JLabel("User ID:")); dialog.add(idField);
        dialog.add(new JLabel("Username:")); dialog.add(userField);
        dialog.add(new JLabel("Password:")); dialog.add(passField);
        dialog.add(new JLabel("Name:")); dialog.add(nameField);
        dialog.add(new JLabel("Gender:")); dialog.add(genderBox);
        dialog.add(new JLabel("Email:")); dialog.add(emailField);
        dialog.add(new JLabel("Phone:")); dialog.add(phoneField);
        dialog.add(new JLabel("Age:")); dialog.add(ageField);
        dialog.add(new JLabel("Role:")); dialog.add(roleBox);

        JButton saveBtn = new JButton("Register");
        saveBtn.addActionListener(e -> {
            if(idField.getText().isEmpty() || userField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "ID and Username are required.");
                return;
            }

            // Construct CSV Line matching the 9-column format + Extra Data
            // ID,Username,Password,Name,Gender,Email,Phone,Age,Role,ExtraData
            String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,NONE",
                idField.getText(), userField.getText(), new String(passField.getPassword()),
                nameField.getText(), genderBox.getSelectedItem(), emailField.getText(),
                phoneField.getText(), ageField.getText(), roleBox.getSelectedItem()
            );

            DataManager.appendData(DataManager.USERS_FILE, line);
            DataManager.logActivity(admin.getId(), "Registered new user: " + userField.getText());
            loadUsersIntoTable(model);
            dialog.dispose();
        });

        dialog.add(new JLabel("")); 
        dialog.add(saveBtn);
        dialog.setVisible(true);
    }

    private void deleteSelectedUser(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        String userId = (String) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete user " + userId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
            List<String> newLines = new ArrayList<>();
            
            for (String[] u : allUsers) {
                if (!u[0].equals(userId)) {
                    newLines.add(String.join(",", u));
                }
            }
            
            DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
            DataManager.logActivity(admin.getId(), "Deleted user: " + userId);
            loadUsersIntoTable(model);
        }
    }

    // ==========================================
    // TAB 2: MODULES & CLASSES
    // ==========================================
    private JPanel createModuleClassPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));

        // --- Left: Modules ---
        JPanel modulePanel = new JPanel(new BorderLayout());
        modulePanel.setBorder(BorderFactory.createTitledBorder("Modules"));
        DefaultTableModel modModel = new DefaultTableModel(new String[]{"Module Code", "Module Name"}, 0);
        JTable modTable = new JTable(modModel);
        loadModules(modModel);
        
        JPanel modInput = new JPanel(new GridLayout(3, 2));
        JTextField modCode = new JTextField();
        JTextField modName = new JTextField();
        JButton addModBtn = new JButton("Add Module");
        
        modInput.add(new JLabel("Code:")); modInput.add(modCode);
        modInput.add(new JLabel("Name:")); modInput.add(modName);
        modInput.add(new JLabel("")); modInput.add(addModBtn);

        addModBtn.addActionListener(e -> {
            if(!modCode.getText().isEmpty()) {
                DataManager.appendData(DataManager.MODULES_FILE, modCode.getText() + "," + modName.getText());
                loadModules(modModel);
                modCode.setText(""); modName.setText("");
            }
        });

        modulePanel.add(new JScrollPane(modTable), BorderLayout.CENTER);
        modulePanel.add(modInput, BorderLayout.SOUTH);

        // --- Right: Classes ---
        JPanel classPanel = new JPanel(new BorderLayout());
        classPanel.setBorder(BorderFactory.createTitledBorder("Classes"));
        DefaultTableModel classModel = new DefaultTableModel(new String[]{"Class Code", "Linked Module"}, 0);
        JTable classTable = new JTable(classModel);
        loadClasses(classModel);

        JPanel classInput = new JPanel(new GridLayout(3, 2));
        JTextField classCode = new JTextField();
        JTextField linkMod = new JTextField(); 
        JButton addClassBtn = new JButton("Add Class");

        classInput.add(new JLabel("Class Code:")); classInput.add(classCode);
        classInput.add(new JLabel("Module Code:")); classInput.add(linkMod);
        classInput.add(new JLabel("")); classInput.add(addClassBtn);

        addClassBtn.addActionListener(e -> {
            if(!classCode.getText().isEmpty()) {
                DataManager.appendData(DataManager.CLASSES_FILE, classCode.getText() + "," + linkMod.getText());
                loadClasses(classModel);
                classCode.setText(""); linkMod.setText("");
            }
        });

        classPanel.add(new JScrollPane(classTable), BorderLayout.CENTER);
        classPanel.add(classInput, BorderLayout.SOUTH);

        panel.add(modulePanel);
        panel.add(classPanel);
        return panel;
    }

    private void loadModules(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> data = DataManager.readData(DataManager.MODULES_FILE);
        for(String[] row : data) model.addRow(row);
    }

    private void loadClasses(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> data = DataManager.readData(DataManager.CLASSES_FILE);
        for(String[] row : data) model.addRow(row);
    }

    // ==========================================
    // TAB 3: GRADING SYSTEM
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
        JButton addGradeBtn = new JButton("Add/Update Grade");
        JButton saveBtn = new JButton("Save All Changes");

        inputPanel.add(new JLabel("Grade:")); inputPanel.add(gradeField);
        inputPanel.add(new JLabel("Min:")); inputPanel.add(minField);
        inputPanel.add(new JLabel("Max:")); inputPanel.add(maxField);
        inputPanel.add(addGradeBtn);
        inputPanel.add(saveBtn);

        addGradeBtn.addActionListener(e -> {
            gradeModel.addRow(new Object[]{gradeField.getText(), minField.getText(), maxField.getText()});
        });

        saveBtn.addActionListener(e -> {
            List<String> lines = new ArrayList<>();
            for(int i=0; i<gradeModel.getRowCount(); i++) {
                String line = gradeModel.getValueAt(i, 0) + "," + 
                              gradeModel.getValueAt(i, 1) + "," + 
                              gradeModel.getValueAt(i, 2);
                lines.add(line);
            }
            DataManager.overwriteFile(DataManager.GRADING_SCALE_FILE, lines);
            JOptionPane.showMessageDialog(this, "Grading Scale Saved!");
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
    // TAB 4: PROFILE MANAGEMENT
    // ==========================================
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("User ID: " + admin.getId()), gbc);

        gbc.gridy++;
        panel.add(new JLabel("Username: " + admin.getUsername()), gbc);

        gbc.gridy++;
        panel.add(new JLabel("Name: " + admin.getName()), gbc);

        gbc.gridy++;
        panel.add(new JLabel("Email: " + admin.getEmail()), gbc);

        gbc.gridy++;
        panel.add(new JLabel("Phone: " + admin.getPhone()), gbc);

        // Edit Button (Placeholder for now)
        gbc.gridy++;
        JButton editBtn = new JButton("Edit Profile");
        editBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Edit Profile Feature Coming Soon!"));
        panel.add(editBtn, gbc);

        return panel;
    }
}