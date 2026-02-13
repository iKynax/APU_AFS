package gui;

import core.DataManager;
import model.*;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // Consistent Theme Colors
    private static final Color HEADER_BG = new Color(70, 130, 180); // Steel Blue
    private static final Color BG_COLOR = new Color(245, 245, 245); // Light Gray
    
    // Path relative to project root
    private static final String IMAGE_REL_PATH = "src/com/afs/gui/images/logo.png"; 

    public MainFrame() {
        setTitle("APU Assessment Feedback System (AFS)");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // --- Create Panels ---
        JPanel roleSelectionPanel = createRoleSelectionPanel();
        
        // Auth Code Panels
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

    // ==========================================
    // 1. ROLE SELECTION
    // ==========================================
    private JPanel createRoleSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Header Section
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 10, 0)); 

        // 1. Title
        JLabel title = new JLabel("APU Assessment Feedback System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(50, 50, 50));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(title);
        
        topPanel.add(Box.createVerticalStrut(25)); // Spacer

        // 2. Logo
        JLabel logoLabel = new JLabel();
        ImageIcon logo = loadResizedIcon(220, 220); 
        if(logo != null) {
            logoLabel.setIcon(logo);
            logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            topPanel.add(logoLabel);
            topPanel.add(Box.createVerticalStrut(10));
        }

        panel.add(topPanel, BorderLayout.NORTH);

        // Buttons Container
        JPanel buttonWrapper = new JPanel(new GridBagLayout()); 
        buttonWrapper.setBackground(Color.WHITE);
        
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 0, 15));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setPreferredSize(new Dimension(300, 240));

        // Using consistent rounded buttons
        buttonPanel.add(createModernButton("Administrator", new Color(70, 130, 180), e -> cardLayout.show(mainPanel, "AdminAuth")));
        buttonPanel.add(createModernButton("Academic Leader", new Color(100, 149, 237), e -> cardLayout.show(mainPanel, "LeaderAuth")));
        buttonPanel.add(createModernButton("Lecturer", new Color(60, 179, 113), e -> cardLayout.show(mainPanel, "LecturerAuth")));
        buttonPanel.add(createModernButton("Student", new Color(255, 140, 0), e -> cardLayout.show(mainPanel, "StudentLogin")));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH; 
        gbc.weighty = 1.0; 
        gbc.insets = new Insets(10, 0, 0, 0); 

        buttonWrapper.add(buttonPanel, gbc);
        panel.add(buttonWrapper, BorderLayout.CENTER);
        
        // Footer
        JLabel footer = new JLabel("Asia Pacific University", SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(20,0,20,0));
        footer.setForeground(Color.GRAY);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }
    
    /**
     * Reusable Modern Button Creator
     */
    private JButton createModernButton(String text, Color bg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text) {
             @Override
             protected void paintComponent(Graphics g) {
                 Graphics2D g2 = (Graphics2D) g.create();
                 g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                 if (getModel().isPressed()) {
                     g2.setColor(bg.darker());
                 } else if (getModel().isRollover()) {
                     g2.setColor(bg.brighter());
                 } else {
                     g2.setColor(bg);
                 }
                 g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                 g2.dispose();
                 super.paintComponent(g);
             }
        };
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (action != null) btn.addActionListener(action);
        return btn;
    }
    
    private JButton createSecondaryButton(String text, java.awt.event.ActionListener action) {
        JButton btn = createModernButton(text, new Color(108, 117, 125), action); 
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        return btn;
    }

    // ==========================================
    // 2. AUTH CODE PANEL
    // ==========================================
    private JPanel createAuthCodePanel(String role, String nextCard) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_COLOR);
        
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel label = new JLabel(role + " Authorization");
        label.setFont(new Font("Arial", Font.BOLD, 22));
        label.setForeground(HEADER_BG);
        card.add(label, gbc);

        gbc.gridy = 1;
        JLabel instr = new JLabel("Please enter the security code to proceed.");
        instr.setForeground(Color.GRAY);
        card.add(instr, gbc);

        gbc.gridy = 2;
        JPasswordField authField = new JPasswordField(15);
        authField.setFont(new Font("Arial", Font.PLAIN, 16));
        authField.setPreferredSize(new Dimension(200, 35));
        card.add(authField, gbc);

        gbc.gridy = 3;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(Color.WHITE);
        
        JButton backBtn = createSecondaryButton("Back", e -> {
            authField.setText("");
            cardLayout.show(mainPanel, "RoleSelection");
        });
        backBtn.setPreferredSize(new Dimension(100, 35));
        
        JButton submitBtn = createModernButton("Verify", new Color(60, 179, 113), e -> {
            String code = new String(authField.getPassword());
            if (DataManager.isValidAuthCode(code, role)) {
                cardLayout.show(mainPanel, nextCard);
                authField.setText(""); 
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Authorization Code!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        });
        submitBtn.setPreferredSize(new Dimension(100, 35)); 

        btnRow.add(backBtn);
        btnRow.add(submitBtn);
        card.add(btnRow, gbc);

        panel.add(card);
        return panel;
    }

    // ==========================================
    // 3. LOGIN PANEL (Validation Added)
    // ==========================================
    private JPanel createLoginPanel(String title, String roleFilter, String registerCard) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_COLOR);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 5, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 

        // Logo Check
        ImageIcon logo = loadResizedIcon(60, 60);
        if(logo != null) {
            JLabel logoLbl = new JLabel(logo);
            logoLbl.setHorizontalAlignment(SwingConstants.CENTER);
            gbc.gridy = 0; 
            card.add(logoLbl, gbc);
            gbc.gridy = 1;
        } else {
            gbc.gridy = 0;
        }

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(HEADER_BG);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(titleLabel, gbc);

        gbc.gridy++;
        card.add(new JLabel("Username:"), gbc);
        
        gbc.gridy++;
        JTextField userField = new JTextField(20);
        userField.setPreferredSize(new Dimension(250, 30));
        card.add(userField, gbc);

        gbc.gridy++;
        card.add(new JLabel("Password:"), gbc);

        gbc.gridy++;
        JPasswordField passField = new JPasswordField(20);
        passField.setPreferredSize(new Dimension(250, 30));
        card.add(passField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(20, 20, 10, 20);
        
        // Modern Login Button
        JButton loginBtn = createModernButton("Login", HEADER_BG, e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword()).trim();
            
            // Login Validation
            if (u.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your username.", "Login Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your password.", "Login Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = DataManager.login(u, p);

            if (user != null && user.getRole().equals(roleFilter)) {
                dispose();
                openDashboard(user);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials or Wrong Role", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        loginBtn.setPreferredSize(new Dimension(250, 40));
        card.add(loginBtn, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 20, 5, 20);
        
        JButton regBtn = new JButton("<html><u>Create New Account</u></html>");
        regBtn.setBorderPainted(false);
        regBtn.setContentAreaFilled(false);
        regBtn.setForeground(Color.BLUE);
        regBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        regBtn.setHorizontalAlignment(SwingConstants.CENTER);
        regBtn.addActionListener(e -> cardLayout.show(mainPanel, registerCard));
        card.add(regBtn, gbc);

        gbc.gridy++;
        JButton backBtn = createSecondaryButton("Back to Menu", e -> cardLayout.show(mainPanel, "RoleSelection"));
        backBtn.setPreferredSize(new Dimension(250, 35));
        card.add(backBtn, gbc);

        panel.add(card);
        return panel;
    }

    // ==========================================
    // 4. REGISTRATION PANEL (Enhanced Validation)
    // ==========================================
    private JPanel createRegistrationPanel(String role, String backCard) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_COLOR);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Register: " + role);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(HEADER_BG);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(titleLabel, gbc);

        // Fields
        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        JTextField nameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JTextField phoneField = new JTextField(15);
        JTextField ageField = new JTextField(5);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female"});
        genderBox.setBackground(Color.WHITE);

        addLabeledRow(card, 1, "Username:", userField);
        addLabeledRow(card, 2, "Password:", passField);
        addLabeledRow(card, 3, "Full Name:", nameField);
        addLabeledRow(card, 4, "Email:", emailField);
        addLabeledRow(card, 5, "Phone:", phoneField);
        
        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 1;
        card.add(new JLabel("Age:"), gbc);
        
        gbc.gridx = 1; 
        JPanel split = new JPanel(new GridLayout(1, 3, 5, 0));
        split.setBackground(Color.WHITE);
        split.add(ageField);
        split.add(new JLabel("Gender:", SwingConstants.RIGHT));
        split.add(genderBox);
        card.add(split, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(Color.WHITE);
        
        JButton registerBtn = createModernButton("Confirm", new Color(60, 179, 113), e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String ageStr = ageField.getText().trim();

            // 1. Basic Empty Check
            if (user.isEmpty() || pass.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty() || ageStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2. Comma Check
            if ((user + pass + name + email + phone).contains(",")) {
                JOptionPane.showMessageDialog(this, "Fields cannot contain commas (,).", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Length Validations
            if (user.length() < 3) {
                JOptionPane.showMessageDialog(this, "Username must be at least 3 characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!pass.matches("^(?=.*[0-9])(?=.*[a-zA-Z]).{6,}$")) {
                JOptionPane.showMessageDialog(this, "Password must be at least 6 characters and contain both letters and numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 4. Regex Validations
            // Basic Email Regex
            if (!Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matcher
						(email).matches()) {
                JOptionPane.showMessageDialog(this, "Invalid Email format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Phone: 10-11 digits only
            if (!phone.matches("\\d{10,11}")) {
                JOptionPane.showMessageDialog(this, "Phone number must be 10-11 digits (no dashes/spaces).", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 5. Age Validation
            try {
                int age = Integer.parseInt(ageStr);
                if (age < 16 || age > 100) {
                    JOptionPane.showMessageDialog(this, "Age must be between 16 and 100.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a valid number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 6. Uniqueness Check (Username, Email, Phone must be unique across ALL roles)
            List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
            for (String[] u : allUsers) {
                if (u.length < 7) continue; 
                // Index 1: Username, Index 5: Email, Index 6: Phone
                if (u[1].equalsIgnoreCase(user)) {
                    JOptionPane.showMessageDialog(this, "Username '" + user + "' is already taken.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (u[5].equalsIgnoreCase(email)) {
                    JOptionPane.showMessageDialog(this, "Email address is already in use.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (u[6].equals(phone)) {
                    JOptionPane.showMessageDialog(this, "Phone number is already associated with an account.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

						// 7. Name Validation (Letters, Spaces, '.', '-', '\'')
						if (!name.matches("^[a-zA-Z .'-]+$")) {
							JOptionPane.showMessageDialog(this, "Name contains invalid characters (Allowed: Letters, spaces, '.', '-', ''').", "Validation Error", JOptionPane.ERROR_MESSAGE);
							return;
						}

            // Generate ID Logic
            String prefix = role.substring(0, 1).toUpperCase();
            String id = prefix + (1000 + new Random().nextInt(9000)); 

            // Ensure ID is unique just in case
            while(true) {
                boolean exists = false;
                for(String[] u : allUsers) { if(u.length > 0 && u[0].equals(id)) { exists = true; break; } }
                if(!exists) break;
                id = prefix + (1000 + new Random().nextInt(9000));
            }

            String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,NONE",
                id, user, pass, name, genderBox.getSelectedItem(), email,
                phone, ageStr, role
            );

            DataManager.appendData(DataManager.USERS_FILE, line);
            JOptionPane.showMessageDialog(this, "Registration Successful! Your ID is: " + id);
            
            userField.setText(""); passField.setText(""); nameField.setText("");
            emailField.setText(""); phoneField.setText(""); ageField.setText("");
            cardLayout.show(mainPanel, backCard);
        });
        registerBtn.setPreferredSize(new Dimension(150, 35));

        JButton backBtn = createSecondaryButton("Cancel", e -> cardLayout.show(mainPanel, backCard));
        backBtn.setPreferredSize(new Dimension(100, 35));

        btnPanel.add(backBtn);
        btnPanel.add(registerBtn);

        gbc.gridy = 7; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 20, 20);
        card.add(btnPanel, gbc);

        panel.add(card);
        return panel;
    }

    // Helper for clean form rows
    private void addLabeledRow(JPanel p, int y, String label, JComponent comp) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 20, 5, 5);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridy = y; gbc.gridx = 0;
        p.add(new JLabel(label), gbc);
        
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 20);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        comp.setPreferredSize(new Dimension(220, 28));
        p.add(comp, gbc);
    }
    
    // Updated Logic: Tries file path AND classpath
    private ImageIcon loadResizedIcon(int w, int h) {
        try {
            Image img = null;

            // 1. Try File Path (Run from Project Root)
            File f = new File(IMAGE_REL_PATH);
            if (f.exists()) {
                img = ImageIO.read(f);
            } 
            // 2. Try Fallback Path (Run from bin or IDE variability)
            else if (new File("APU_AFS/" + IMAGE_REL_PATH).exists()) {
                img = ImageIO.read(new File("APU_AFS/" + IMAGE_REL_PATH));
            }
            // 3. Try Classpath (If compiled) - for /com/afs/gui/images/logo.png
            else {
                InputStream is = getClass().getResourceAsStream("images/logo.png");
                if (is != null) img = ImageIO.read(is);
            }

            if (img != null) {
                return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
            }
        } catch (Exception e) { System.out.println("Image load failed: " + e.getMessage()); }
        return null;
    }

    private void openDashboard(User user) {
        if (user instanceof Administrator) new AdminDashboard((Administrator) user);
        else if (user instanceof AcademicLeader) new AcademicLeaderDashboard((AcademicLeader) user);
        else if (user instanceof Lecturer) new LecturerDashboard((Lecturer) user);
        else if (user instanceof Student) new StudentDashboard((Student) user);
    }
}