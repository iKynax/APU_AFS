package com.afs.gui;

import com.afs.core.DataManager;
import com.afs.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class AcademicLeaderDashboard extends JFrame {
    private AcademicLeader leader;
    private JTabbedPane tabbedPane;

    public AcademicLeaderDashboard(AcademicLeader leader) {
        this.leader = leader;
        setTitle("Academic Leader Dashboard - " + leader.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 179, 113));
        JLabel titleLabel = new JLabel(" Academic Supervision", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> { dispose(); new MainFrame().setVisible(true); });
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Module Management", createModulePanel()); // NEW
        tabbedPane.addTab("Lecturer Allocation", createAllocationPanel());
        tabbedPane.addTab("Performance Reports", createReportPanel());
        tabbedPane.addTab("My Profile", createProfilePanel()); // UPDATED

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: MODULE MANAGEMENT (NEW)
    // ==========================================
    private JPanel createModulePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        DefaultTableModel model = new DefaultTableModel(new String[]{"Module Code", "Module Name", "Created By"}, 0);
        JTable table = new JTable(model);
        loadModules(model);
        
        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        JTextField codeF = new JTextField();
        JTextField nameF = new JTextField();
        JButton addBtn = new JButton("Create Module");
        
        inputPanel.add(new JLabel("Module Code:")); inputPanel.add(codeF);
        inputPanel.add(new JLabel("Module Name:")); inputPanel.add(nameF);
        inputPanel.add(new JLabel("")); inputPanel.add(addBtn);
        
        addBtn.addActionListener(e -> {
            if(!codeF.getText().isEmpty()) {
                // Format: Code,Name,LeaderID
                String line = codeF.getText() + "," + nameF.getText() + "," + leader.getId();
                DataManager.appendData(DataManager.MODULES_FILE, line);
                loadModules(model);
                codeF.setText(""); nameF.setText("");
            }
        });
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadModules(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> mods = DataManager.readData(DataManager.MODULES_FILE);
        for(String[] m : mods) {
            String creator = (m.length > 2) ? m[2] : "Unknown";
            model.addRow(new Object[]{m[0], m[1], creator});
        }
    }

    // ==========================================
    // TAB 2: LECTURER ALLOCATION (Keep)
    // ==========================================
    private JPanel createAllocationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Lecturer ID", "Name", "Assigned Modules"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        loadLecturers(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel assignPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> moduleBox = new JComboBox<>();
        loadModulesIntoBox(moduleBox);
        JButton assignBtn = new JButton("Assign Module");
        
        assignBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String lectId = (String) model.getValueAt(row, 0);
                String mod = ((String) moduleBox.getSelectedItem()).split(":")[0];
                assignModuleToLecturer(lectId, mod);
                loadLecturers(model);
            }
        });

        assignPanel.add(new JLabel("Select Module:")); assignPanel.add(moduleBox); assignPanel.add(assignBtn);
        panel.add(assignPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadLecturers(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        for (String[] u : users) {
            // Check if role is Lecturer (Index 8)
            if (u.length >= 9 && u[8].equals("Lecturer")) {
                String modules = (u.length > 9) ? u[9] : "NONE";
                model.addRow(new Object[]{u[0], u[3], modules});
            }
        }
    }
    
    private void loadModulesIntoBox(JComboBox<String> box) {
        box.removeAllItems();
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);
        for (String[] m : modules) if (m.length >= 2) box.addItem(m[0] + ": " + m[1]);
    }

    private void assignModuleToLecturer(String lecturerId, String moduleCode) {
        List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
        List<String> newLines = new ArrayList<>();
        for (String[] u : allUsers) {
            if (u[0].equals(lecturerId)) {
                String current = (u.length > 9) ? u[9] : "NONE";
                if (current.equals("NONE")) current = moduleCode;
                else if (!current.contains(moduleCode)) current += ";" + moduleCode;
                
                List<String> parts = new ArrayList<>(Arrays.asList(u));
                if (parts.size() <= 9) parts.add(current); else parts.set(9, current);
                newLines.add(String.join(",", parts));
            } else newLines.add(String.join(",", u));
        }
        DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
    }

    // ==========================================
    // TAB 3: REPORTS (Keep)
    // ==========================================
    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 1. Calculate Statistics
        List<String[]> results = DataManager.readData(DataManager.RESULTS_FILE);
        // Format: StudentID, ModuleID, Assessment, Marks, Grade, Feedback
        
        int totalStudents = results.size();
        double totalMarks = 0;
        int distinctions = 0;
        int failures = 0;
        Map<String, Double> moduleMarks = new HashMap<>();
        Map<String, Integer> moduleCounts = new HashMap<>();

        for (String[] r : results) {
            if (r.length < 5) continue;
            try {
                double mark = Double.parseDouble(r[3]);
                totalMarks += mark;
                
                if (mark >= 75) distinctions++; // Assuming 75 is distinction
                if (mark < 50) failures++;      // Assuming 50 is pass

                String mod = r[1];
                moduleMarks.put(mod, moduleMarks.getOrDefault(mod, 0.0) + mark);
                moduleCounts.put(mod, moduleCounts.getOrDefault(mod, 0) + 1);
            } catch (NumberFormatException e) { /* Ignore bad data */ }
        }

        double avgMark = (totalStudents > 0) ? totalMarks / totalStudents : 0;

        // 2. Summary Text Panel (Top)
        JPanel statsPanel = new JPanel(new GridLayout(1, 5));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Key Performance Indicators (KPIs)"));
        statsPanel.add(createStatCard("Total Graded", String.valueOf(totalStudents)));
        statsPanel.add(createStatCard("Overall Avg", String.format("%.2f", avgMark)));
        statsPanel.add(createStatCard("Distinctions", String.valueOf(distinctions)));
        statsPanel.add(createStatCard("Failures", String.valueOf(failures)));
        statsPanel.add(createStatCard("Active Modules", String.valueOf(moduleCounts.size())));
        
        panel.add(statsPanel, BorderLayout.NORTH);

        // 3. Visual Chart (Center) - Custom Painting
        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawBarChart(g, getWidth(), getHeight(), moduleMarks, moduleCounts);
            }
        };
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("Average Marks per Module"));
        
        panel.add(chartPanel, BorderLayout.CENTER);
        
        JButton refreshBtn = new JButton("Refresh Reports");
        refreshBtn.addActionListener(e -> {
            panel.removeAll();
            panel.add(createReportPanel(), BorderLayout.CENTER); // Re-create
            panel.revalidate();
        });
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        p.setBackground(new Color(240, 255, 240)); // Honeydew
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setFont(new Font("Arial", Font.BOLD, 20));
        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private void drawBarChart(Graphics g, int w, int h, Map<String, Double> marks, Map<String, Integer> counts) {
        if (marks.isEmpty()) {
            g.drawString("No data available to display chart.", w/2 - 50, h/2);
            return;
        }

        int barWidth = 50;
        int spacing = 30;
        int x = 50;
        int maxBarHeight = h - 100;

        g.setColor(Color.BLACK);
        g.drawLine(40, h - 40, w - 20, h - 40); // X-Axis
        g.drawLine(40, 20, 40, h - 40);         // Y-Axis

        for (String mod : marks.keySet()) {
            double total = marks.get(mod);
            int count = counts.get(mod);
            double avg = total / count;

            int barHeight = (int) ((avg / 100.0) * maxBarHeight);
            
            // Draw Bar
            g.setColor(new Color(100, 149, 237)); // Cornflower Blue
            g.fillRect(x, h - 40 - barHeight, barWidth, barHeight);
            
            // Draw Border
            g.setColor(Color.BLACK);
            g.drawRect(x, h - 40 - barHeight, barWidth, barHeight);

            // Draw Label (Module)
            g.drawString(mod, x, h - 25);
            
            // Draw Value (Avg)
            g.drawString(String.format("%.1f", avg), x + 10, h - 45 - barHeight);

            x += barWidth + spacing;
        }
    }

    // ==========================================
    // TAB 4: PROFILE (Updated with Edit)
    // ==========================================
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        
        JTextField nameF = new JTextField(leader.getName());
        JTextField emailF = new JTextField(leader.getEmail());
        JTextField phoneF = new JTextField(leader.getPhone());
        
        panel.add(new JLabel("Name:")); panel.add(nameF);
        panel.add(new JLabel("Email:")); panel.add(emailF);
        panel.add(new JLabel("Phone:")); panel.add(phoneF);
        panel.add(new JLabel("")); 
        
        JButton updateBtn = new JButton("Update Profile");
        updateBtn.addActionListener(e -> {
            leader.setName(nameF.getText());
            leader.setEmail(emailF.getText());
            leader.setPhone(phoneF.getText());
            
            // Update File
            List<String[]> all = DataManager.readData(DataManager.USERS_FILE);
            List<String> newLines = new ArrayList<>();
            for(String[] u : all) {
                if(u[0].equals(leader.getId())) {
                    // ID,User,Pass,Name,Gen,Email,Phone,Age,Role,Extra
                    u[3] = leader.getName();
                    u[5] = leader.getEmail();
                    u[6] = leader.getPhone();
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