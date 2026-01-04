package com.afs.gui;

import com.afs.core.DataManager;
import com.afs.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    public MainFrame() {
        setTitle("APU Assessment Feedback System (AFS)");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // --- Create Panels ---
        JPanel roleSelectionPanel = createRoleSelectionPanel();
        
        // Auth Code Panels (For Staff/Admin)
        JPanel adminAuthPanel = createAuthCodePanel("Administrator", "AdminLogin");
        JPanel leaderAuthPanel = createAuthCodePanel("AcademicLeader", "LeaderLogin");
        JPanel lecturerAuthPanel = createAuthCodePanel("Lecturer", "LecturerLogin");

        // Login Panels
        JPanel adminLoginPanel = createLoginPanel("Administrator Login", "Administrator", "AdminRegister");
        JPanel leaderLoginPanel = createLoginPanel("Academic Leader Login", "AcademicLeader", "LeaderRegister");
        JPanel lecturerLoginPanel = createLoginPanel("Lecturer Login", "Lecturer", "LecturerRegister");
        JPanel studentLoginPanel = createLoginPanel("Student Login", "Student", "StudentRegister");

        // Registration Panels
        JPanel adminRegisterPanel = createRegistrationPanel("Administrator", "AdminLogin");
        JPanel leaderRegisterPanel = createRegistrationPanel("AcademicLeader", "LeaderLogin");
        JPanel lecturerRegisterPanel = createRegistrationPanel("Lecturer", "LecturerLogin");
        JPanel studentRegisterPanel = createRegistrationPanel("Student", "StudentLogin");

        // --- Add to CardLayout ---
        mainPanel.add(roleSelectionPanel, "RoleSelection");
        
        mainPanel.add(adminAuthPanel, "AdminAuth");
        mainPanel.add(leaderAuthPanel, "LeaderAuth");
        mainPanel.add(lecturerAuthPanel, "LecturerAuth");

        mainPanel.add(adminLoginPanel, "AdminLogin");
        mainPanel.add(leaderLoginPanel, "LeaderLogin");
        mainPanel.add(lecturerLoginPanel, "LecturerLogin");
        mainPanel.add(studentLoginPanel, "StudentLogin");

        mainPanel.add(adminRegisterPanel, "AdminRegister");
        mainPanel.add(leaderRegisterPanel, "LeaderRegister");
        mainPanel.add(lecturerRegisterPanel, "LecturerRegister");
        mainPanel.add(studentRegisterPanel, "StudentRegister");

        add(mainPanel);
        cardLayout.show(mainPanel, "RoleSelection");
    }

    private JPanel createRoleSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));

        JLabel title = new JLabel("APU Assessment Feedback System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));
        panel.add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(new Color(245, 245, 245));

        // Create Buttons
        JButton adminBtn = createStyledButton("Administrator");
        JButton leaderBtn = createStyledButton("Academic Leader");
        JButton lecturerBtn = createStyledButton("Lecturer");
        JButton studentBtn = createStyledButton("Student");

        // Add Actions
        adminBtn.addActionListener(e -> cardLayout.show(mainPanel, "AdminAuth"));
        leaderBtn.addActionListener(e -> cardLayout.show(mainPanel, "LeaderAuth"));
        lecturerBtn.addActionListener(e -> cardLayout.show(mainPanel, "LecturerAuth"));
        studentBtn.addActionListener(e -> cardLayout.show(mainPanel, "StudentLogin")); // Students skip Auth Code

        // Add to Panel
        buttonPanel.add(adminBtn);
        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(leaderBtn);
        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(lecturerBtn);
        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(studentBtn);

        panel.add(buttonPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAuthCodePanel(String role, String nextCard) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel label = new JLabel("Enter " + role + " Authorization Code:");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(label, gbc);

        JPasswordField authField = new JPasswordField(20);
        authField.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 1;
        panel.add(authField, gbc);

        JButton submitBtn = new JButton("Submit");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        submitBtn.addActionListener(e -> {
            String code = new String(authField.getPassword());
            if (DataManager.isValidAuthCode(code, role)) {
                cardLayout.show(mainPanel, nextCard);
                authField.setText(""); // Clear for security
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Authorization Code!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        });
        gbc.gridy = 2;
        panel.add(submitBtn, gbc);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "RoleSelection"));
        gbc.gridy = 3;
        panel.add(backBtn, gbc);

        return panel;
    }

    private JPanel createLoginPanel(String title, String roleFilter, String registerCard) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);
        JTextField userField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        JPasswordField passField = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(70, 130, 180));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());
            User user = DataManager.login(u, p);

            if (user != null && user.getRole().equals(roleFilter)) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose();
                openDashboard(user);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials or Wrong Role", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(loginBtn, gbc);

        // Registration Link
        JButton registerLink = new JButton("Don't have an account? Register here");
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setForeground(Color.BLUE);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addActionListener(e -> cardLayout.show(mainPanel, registerCard));
        gbc.gridy = 4;
        panel.add(registerLink, gbc);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "RoleSelection"));
        gbc.gridy = 5;
        panel.add(backBtn, gbc);

        return panel;
    }

    private JPanel createRegistrationPanel(String role, String backCard) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255)); // Alice Blue
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel(role + " Registration");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(titleLabel, gbc);

        // Fields
        JTextField userField = new JTextField(20);
        JPasswordField passField = new JPasswordField(20);
        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JTextField ageField = new JTextField(5);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female"});

        addField(panel, gbc, 1, "Username:", userField);
        addField(panel, gbc, 2, "Password:", passField);
        addField(panel, gbc, 3, "Full Name:", nameField);
        addField(panel, gbc, 4, "Email:", emailField);
        addField(panel, gbc, 5, "Phone:", phoneField);
        addField(panel, gbc, 6, "Age:", ageField);
        addField(panel, gbc, 7, "Gender:", genderBox);

        // Buttons
        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        
        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(60, 179, 113));
        registerBtn.setForeground(Color.WHITE);
        
        JButton backBtn = new JButton("Cancel");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, backCard));

        registerBtn.addActionListener(e -> {
            // Validation
            if (userField.getText().isEmpty() || new String(passField.getPassword()).isEmpty() || 
                nameField.getText().isEmpty() || ageField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Integer.parseInt(ageField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Generate ID
            String prefix = role.substring(0, 1).toUpperCase();
            String id = prefix + (1000 + new Random().nextInt(9000)); // Simple Random ID

            // Save to File
            // Format: ID,Username,Password,Name,Gender,Email,Phone,Age,Role,ExtraData
            String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,NONE",
                id, userField.getText(), new String(passField.getPassword()),
                nameField.getText(), genderBox.getSelectedItem(), emailField.getText(),
                phoneField.getText(), ageField.getText(), role
            );

            DataManager.appendData(DataManager.USERS_FILE, line);
            JOptionPane.showMessageDialog(this, "Registration Successful! Your ID is: " + id);
            
            // Clear fields
            userField.setText(""); passField.setText(""); nameField.setText("");
            emailField.setText(""); phoneField.setText(""); ageField.setText("");
            
            cardLayout.show(mainPanel, backCard);
        });

        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);

        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnPanel, gbc);

        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridwidth = 1;
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel(label), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(field, gbc);
    }

    private void openDashboard(User user) {
        if (user instanceof Administrator) new AdminDashboard((Administrator) user);
        else if (user instanceof AcademicLeader) new AcademicLeaderDashboard((AcademicLeader) user);
        else if (user instanceof Lecturer) new LecturerDashboard((Lecturer) user);
        else if (user instanceof Student) new StudentDashboard((Student) user);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 20));
        btn.setPreferredSize(new Dimension(300, 50));
        btn.setMaximumSize(new Dimension(300, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}