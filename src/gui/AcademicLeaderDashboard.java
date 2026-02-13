package gui;

import core.DataManager;
import model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class AcademicLeaderDashboard extends JFrame {
    private AcademicLeader leader;
    private JTabbedPane tabbedPane;

    // --- State: Module Management ---
    private List<String[]> moduleMasterList = new ArrayList<>();
    private DefaultTableModel moduleModel;
    private String currentModSearchText = "";
    private String currentModSort = "Code (Asc)";
    private JLabel moduleStatusLabel;

    // --- State: Lecturer Allocation ---
    private List<String[]> lecturerMasterList = new ArrayList<>();
    private DefaultTableModel allocationModel;
    private String currentAllocSearchText = "";
    private String currentAllocSort = "Name (A-Z)";
    private JLabel allocStatusLabel;

    public AcademicLeaderDashboard(AcademicLeader leader) {
        this.leader = leader;
        setTitle("Academic Dashboard - " + leader.getName());
        setSize(1200, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 179, 113)); 

        JLabel titleLabel = new JLabel(" Academic Administration", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userInfoPanel.setOpaque(false);
        userInfoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 10));
        
        JLabel userLabel = new JLabel("Logged in as: " + leader.getName() + " (Leader)");
        userLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        userLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userLabel);
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(userInfoPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Data Pre-load
        refreshModuleList();
        refreshLecturerList();

        // 3. Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        tabbedPane.addTab("Module Management", createModulePanel());
        tabbedPane.addTab("Lecturer Allocation", createAllocationPanel());
        tabbedPane.addTab("Performance Reports", createReportPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: MODULE MANAGEMENT
    // ==========================================
    private JPanel createModulePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        refreshModuleList();

        // A. Top Container
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // Creation Block - Reduced horizontal gap from 15 to 5
        JPanel createPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 10));
        createPanel.setBorder(BorderFactory.createTitledBorder("Module Creation"));
        
        JTextField codeField = new JTextField(8);
        JTextField nameField = new JTextField(15);
        JTextField descField = new JTextField(15); // Reduced width
        
        JButton createBtn = createStyledButton("Create Module", new Color(60, 179, 113));
        JButton updateBtn = createStyledButton("Update Selected", new Color(70, 130, 180));
        JButton deleteBtn = createStyledButton("Delete Selected", new Color(220, 53, 69));

        createPanel.add(new JLabel("Code (M...):")); createPanel.add(codeField);
        createPanel.add(new JLabel("Name:")); createPanel.add(nameField);
        createPanel.add(new JLabel("Desc:")); createPanel.add(descField);
        createPanel.add(createBtn);
        // Removed Separator to save space
        createPanel.add(updateBtn);
        createPanel.add(deleteBtn);

        topContainer.add(createPanel);
        topContainer.add(Box.createVerticalStrut(10));

        // Toolbar
        JTextField searchField = new JTextField(20);
        JButton sortBtn = createStyledButton("Sort: Code (Asc)", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> { currentModSearchText = searchField.getText().trim(); updateModuleTable(); };
        Runnable onSort = () -> {
            String[] criteria = {"Code (Asc)", "Name (A-Z)"};
            String choice = (String) JOptionPane.showInputDialog(this, "Sort:", "Sort Modules", JOptionPane.QUESTION_MESSAGE, null, criteria, currentModSort);
            if(choice != null) { currentModSort = choice; sortBtn.setText("Sort: " + choice); updateModuleTable(); }
        };
        Runnable onClear = () -> { searchField.setText(""); currentModSearchText = ""; updateModuleTable(); };

        topContainer.add(createSearchAndFilterPanel(searchField, onSearch, null, null, sortBtn, onSort, onClear));
        panel.add(topContainer, BorderLayout.NORTH);

        // B. Table
        moduleModel = new DefaultTableModel(new String[]{"Code", "Name", "Description", "Created By"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(moduleModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // C. Status
        moduleStatusLabel = new JLabel("Total Modules: 0");
        moduleStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(moduleStatusLabel, BorderLayout.SOUTH);

        // --- Logic ---
        createBtn.addActionListener(e -> {
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            
            if(code.isEmpty() || name.isEmpty()) { showError("Code and Name are required."); return; }
            if(!code.startsWith("M")) { showError("Module Code must start with 'M' (e.g., M101)."); return; }
            if(desc.contains(",")) { showError("Description cannot contain commas."); return; }
            if(desc.isEmpty()) desc = "-";

            for(String[] m : moduleMasterList) {
                if(m[0].equalsIgnoreCase(code)) { showError("Module Code already exists."); return; }
            }

            String line = code + "," + name + "," + desc + "," + leader.getId();
            DataManager.appendData(DataManager.MODULES_FILE, line);
            refreshModuleList(); updateModuleTable();
            codeField.setText(""); nameField.setText(""); descField.setText("");
            JOptionPane.showMessageDialog(this, "Module Created!");
        });

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { showError("Select a module to update."); return; }
            String code = (String) moduleModel.getValueAt(row, 0);
            
            JPanel p = new JPanel(new GridLayout(2, 2));
            JTextField editName = new JTextField((String) moduleModel.getValueAt(row, 1));
            JTextField editDesc = new JTextField((String) moduleModel.getValueAt(row, 2));
            p.add(new JLabel("Name:")); p.add(editName);
            p.add(new JLabel("Description:")); p.add(editDesc);
            
            int res = JOptionPane.showConfirmDialog(this, p, "Update Module " + code, JOptionPane.OK_CANCEL_OPTION);
            if(res == JOptionPane.OK_OPTION) {
                List<String> newLines = new ArrayList<>();
                for(String[] m : moduleMasterList) {
                    if(m[0].equals(code)) {
                        String id = (m.length > 3) ? m[3] : leader.getId();
                        newLines.add(code + "," + editName.getText() + "," + editDesc.getText() + "," + id);
                    } else { newLines.add(String.join(",", m)); }
                }
                DataManager.overwriteFile(DataManager.MODULES_FILE, newLines);
                refreshModuleList(); updateModuleTable();
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { showError("Select a module to delete."); return; }
            String code = (String) moduleModel.getValueAt(row, 0);

            if(JOptionPane.showConfirmDialog(this, "Delete " + code + "?\nWarning: Ensure no classes or assignments are linked.", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                List<String> newLines = new ArrayList<>();
                for(String[] m : moduleMasterList) {
                    if(!m[0].equals(code)) newLines.add(String.join(",", m));
                }
                DataManager.overwriteFile(DataManager.MODULES_FILE, newLines);
                refreshModuleList(); updateModuleTable();
            }
        });

        updateModuleTable();
        return panel;
    }

    // ==========================================
    // TAB 2: LECTURER ALLOCATION
    // ==========================================
    private JPanel createAllocationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        refreshLecturerList();

        // A. Top Container (Action Panel at Top)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // Manage Allocations Block
        JPanel allocActionPanel = new JPanel(new BorderLayout());
        allocActionPanel.setBorder(BorderFactory.createTitledBorder("Manage Allocations"));
        
        JPanel actionForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        JComboBox<String> moduleBox = new JComboBox<>();
        loadModulesIntoBox(moduleBox);
        
        JButton refreshBtn = createStyledButton("Refresh Modules", new Color(176, 196, 222));
        refreshBtn.setForeground(Color.DARK_GRAY);
        JButton assignBtn = createStyledButton("Assign to Selected", new Color(60, 179, 113));
        JButton deleteAllocBtn = createStyledButton("Remove Allocation", new Color(220, 53, 69));

        actionForm.add(new JLabel("Select Module:")); actionForm.add(moduleBox);
        actionForm.add(refreshBtn); 
        actionForm.add(assignBtn);
        actionForm.add(new JSeparator(SwingConstants.VERTICAL));
        actionForm.add(deleteAllocBtn);
        
        allocActionPanel.add(actionForm, BorderLayout.CENTER);
        topContainer.add(allocActionPanel);
        topContainer.add(Box.createVerticalStrut(10));

        // Toolbar
        JTextField searchField = new JTextField(20);
        JButton sortBtn = createStyledButton("Sort: Name (A-Z)", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> { currentAllocSearchText = searchField.getText().trim(); updateAllocTable(); };
        Runnable onSort = () -> {
            String[] opts = {"Name (A-Z)", "ID (Asc)"};
            String c = (String) JOptionPane.showInputDialog(this, "Sort:", "Sort", JOptionPane.QUESTION_MESSAGE, null, opts, currentAllocSort);
            if(c != null) { currentAllocSort = c; sortBtn.setText("Sort: " + c); updateAllocTable(); }
        };
        Runnable onClear = () -> { searchField.setText(""); currentAllocSearchText = ""; updateAllocTable(); };
        
        topContainer.add(createSearchAndFilterPanel(searchField, onSearch, null, null, sortBtn, onSort, onClear));
        panel.add(topContainer, BorderLayout.NORTH);

        // B. Table
        allocationModel = new DefaultTableModel(new String[]{"Lecturer ID", "Lecturer Name", "Assigned Module"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(allocationModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // C. Status
        allocStatusLabel = new JLabel("Total Lecturers: 0");
        allocStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        allocStatusLabel.setBorder(BorderFactory.createEmptyBorder(5,0,5,0));
        panel.add(allocStatusLabel, BorderLayout.SOUTH);

        // --- Logic ---
        refreshBtn.addActionListener(e -> { refreshModuleList(); loadModulesIntoBox(moduleBox); });

        assignBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { showError("Select a Lecturer first."); return; }
            if(moduleBox.getSelectedItem() == null) return;
            
            String lectId = (String) allocationModel.getValueAt(row, 0);
            String currentAssign = (String) allocationModel.getValueAt(row, 2);
            String targetMod = ((String) moduleBox.getSelectedItem()).split(":")[0];

            if(!currentAssign.equals("NONE") && !currentAssign.isEmpty()) {
                showError("This lecturer is already assigned to " + currentAssign + ".\nOne-to-One rule applies.");
                return;
            }
            // Check if Module is mapped to anyone
            for(String[] u : lecturerMasterList) {
                if(u.length > 9 && u[9].equals(targetMod)) {
                    showError("Module " + targetMod + " is already assigned to " + u[3] + " (" + u[0] + ")."); return;
                }
            }
            updateLecturerModule(lectId, targetMod);
            refreshLecturerList(); updateAllocTable();
            JOptionPane.showMessageDialog(this, "Assigned Successfully!");
        });

        deleteAllocBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { showError("Select a Lecturer."); return; }
            String lectId = (String) allocationModel.getValueAt(row, 0);
            String current = (String) allocationModel.getValueAt(row, 2);
            if(current.equals("NONE")) return;

            if(JOptionPane.showConfirmDialog(this, "Remove module " + current + " from " + lectId + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                updateLecturerModule(lectId, "NONE");
                refreshLecturerList(); updateAllocTable();
            }
        });

        updateAllocTable();
        return panel;
    }

    // ==========================================
    // TAB 3: PERFORMANCE REPORTS (Vertical Dashboard)
    // ==========================================
    private JPanel createReportPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        buildReportDashboard(mainPanel);
        return mainPanel;
    }

    private void buildReportDashboard(JPanel panel) {
        panel.removeAll(); // Clear existing content
        
        // Use a Wrapper Panel to handle scrolling
        JPanel wrapper = new JPanel(new BorderLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(245, 245, 245));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 1. Compile Data - Updated to use DataManager constants - Updated to use DataManager constants
        List<String[]> results = DataManager.readData(DataManager.RESULTS_FILE);
        List<String[]> assessments = DataManager.readData(DataManager.ASSESSMENTS_FILE);
        List<String[]> comments = DataManager.readData(DataManager.COMMENTS_FILE);
        List<String[]> submissions = DataManager.readData(DataManager.SUBMISSIONS_FILE);
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        
        // Advanced Metrics Calculation
        Set<String> uniqueStudents = new HashSet<>();
        Map<String, List<Double>> moduleScores = new HashMap<>(); // ModID -> Marks
        Map<String, Integer> gradeDist = new HashMap<>(); 
        gradeDist.put("A", 0); gradeDist.put("B", 0); gradeDist.put("C", 0); gradeDist.put("D", 0); gradeDist.put("F", 0);

        Map<String, Integer> studentFailCount = new HashMap<>();

        int passCount = 0;
        int failCount = 0;
        
        for(String[] r : results) {
            if(r.length < 5) continue;
            try {
                String sid = r[0];
                double mark = Double.parseDouble(r[3]);
                String mod = r[1];
                String gradeRaw = r[4].substring(0, 1).toUpperCase(); 
                
                uniqueStudents.add(sid);
                moduleScores.putIfAbsent(mod, new ArrayList<>());
                moduleScores.get(mod).add(mark);
                
                if(mark >= 50) {
                    passCount++; 
                } else {
                    failCount++;
                    studentFailCount.put(sid, studentFailCount.getOrDefault(sid, 0) + 1);
                }
                
                // Simple Grade grouping
                if(gradeRaw.startsWith("A")) gradeDist.put("A", gradeDist.get("A") + 1);
                else if(gradeRaw.startsWith("B")) gradeDist.put("B", gradeDist.get("B") + 1);
                else if(gradeRaw.startsWith("C")) gradeDist.put("C", gradeDist.get("C") + 1);
                else if(gradeRaw.startsWith("D")) gradeDist.put("D", gradeDist.get("D") + 1);
                else gradeDist.put("F", gradeDist.get("F") + 1);

            } catch(Exception e) {}
        }
        
        long totalStudentAccounts = users.stream().filter(u -> u.length > 8 && u[8].equals("Student")).count();
        int atRiskStudents = (int) studentFailCount.values().stream().filter(count -> count >= 1).count();
        int pendingGrading = Math.max(0, submissions.size() - results.size());
        
        String bestMod = "N/A", worstMod = "N/A";
        double highestAvg = -1, lowestAvg = 101;
        
        for(Map.Entry<String, List<Double>> entry : moduleScores.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(d -> d).average().orElse(0);
            if(avg > highestAvg) { highestAvg = avg; bestMod = entry.getKey(); }
            if(avg < lowestAvg)  { lowestAvg = avg; worstMod = entry.getKey(); }
        }

        // --- SECTION 0: ACTIONS ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        JButton refreshBtn = createStyledButton("Refresh Reports", new Color(60, 179, 113));
        refreshBtn.addActionListener(e -> buildReportDashboard(panel));
        actionPanel.add(refreshBtn);
        contentPanel.add(actionPanel);

        // --- SECTION 1: IMPACTFUL INSIGHTS (ACTIONABLE KPI) ---
        JPanel overviewPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        overviewPanel.setOpaque(false);
        overviewPanel.setMaximumSize(new Dimension(2000, 100)); // Limit height
        
        overviewPanel.add(createReportCard("Pending Grading", pendingGrading + " Papers", 
            pendingGrading > 5 ? new Color(220, 53, 69) : new Color(40, 167, 69)));
            
        overviewPanel.add(createReportCard("At-Risk Students", atRiskStudents + " / " + totalStudentAccounts, 
            new Color(255, 140, 0))); 

        overviewPanel.add(createReportCard("Active Modules", moduleScores.size() + " Modules", new Color(100, 149, 237)));
        
        double avgFeedback = totalStudentAccounts > 0 ? (double)comments.size() / totalStudentAccounts : 0;
        overviewPanel.add(createReportCard("Avg Feedback/Student", String.format("%.1f msgs", avgFeedback), new Color(106, 27, 154)));
        
        contentPanel.add(overviewPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // --- SECTION 2: MODULE PERFORMANCE CHART ---
        JPanel report1 = new JPanel(new BorderLayout());
        report1.setBackground(Color.WHITE);
        report1.setBorder(BorderFactory.createTitledBorder("Report 1: Module Performance Analysis"));
        report1.setMaximumSize(new Dimension(2000, 300));
        report1.setPreferredSize(new Dimension(800, 250)); // Enforce Height

        final Map<String, List<Double>> finalScores = moduleScores;
        JPanel barChart = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if(finalScores.isEmpty()) return;
                
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth(); int h = getHeight();
                int barCount = finalScores.size();
                int barWidth = Math.min(60, (w - 40) / barCount);
                int maxH = h - 60;
                int x = 20;

                for(String mod : finalScores.keySet()) {
                    List<Double> marks = finalScores.get(mod);
                    double avg = marks.stream().mapToDouble(d -> d).average().orElse(0);
                    
                    int barH = (int)((avg / 100.0) * maxH);
                    
                    // Bar
                    g2.setColor(new Color(70, 130, 180));
                    g2.fillRect(x, h - 30 - barH, barWidth - 10, barH);
                    
                    // Text
                    g2.setColor(Color.BLACK);
                    String label = mod.length() > 6 ? mod.substring(0,5) : mod;
                    g2.drawString(label, x, h - 15);
                    g2.setColor(Color.WHITE);
                    if(barH > 20) g2.drawString(String.format("%.0f", avg), x + 5, h - 35);
                    
                    x += barWidth;
                }
            }
        };
        // CRITICAL FIX: Set Size for Canvas
        barChart.setPreferredSize(new Dimension(400, 200));
        barChart.setBackground(Color.WHITE);
        
        JPanel report1KPIs = new JPanel(new GridLayout(2, 1));
        report1KPIs.setPreferredSize(new Dimension(250, 0));
        report1KPIs.setBackground(Color.WHITE);
        report1KPIs.add(createReportCard("Highest Avg", bestMod + " (" + String.format("%.0f", highestAvg) + ")", new Color(46, 139, 87)));
        report1KPIs.add(createReportCard("Target for Review", worstMod + " (" + String.format("%.0f", lowestAvg) + ")", new Color(178, 34, 34)));
        
        report1.add(barChart, BorderLayout.CENTER);
        report1.add(report1KPIs, BorderLayout.EAST);
        contentPanel.add(report1);
        contentPanel.add(Box.createVerticalStrut(20));

        // --- SECTION 3: OUTCOME REPORT ---
        JPanel report2 = new JPanel(new BorderLayout());
        report2.setBackground(Color.WHITE);
        report2.setBorder(BorderFactory.createTitledBorder("Report 2: Pass/Fail Outcome Analysis"));
        report2.setMaximumSize(new Dimension(2000, 250));
        
        final int fPass = passCount; final int fFail = failCount;
        JPanel pieChart = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (fPass + fFail == 0) return;
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int size = Math.min(getWidth(), getHeight()) - 20;
                int x = (getWidth() - size) / 2; 
                int y = 10;
                double total = fPass + fFail;
                int anglePass = (int) ((fPass / total) * 360);
                
                g2.setColor(new Color(60, 179, 113)); g2.fillArc(x, y, size, size, 0, anglePass);
                g2.setColor(new Color(220, 53, 69)); g2.fillArc(x, y, size, size, anglePass, 360 - anglePass);
            }
        };
        pieChart.setPreferredSize(new Dimension(200, 200));
        pieChart.setBackground(Color.WHITE);

        JPanel report2KPIs = new JPanel(new GridLayout(2, 1));
        report2KPIs.setPreferredSize(new Dimension(250, 0));
        report2KPIs.setBackground(Color.WHITE);
        
        double passRate = (fPass + fFail > 0) ? (double)fPass/(fPass+fFail)*100 : 0;
        report2KPIs.add(createReportCard("Institutional Pass Rate", String.format("%.1f%%", passRate), new Color(60, 179, 113)));
        report2KPIs.add(createReportCard("Total Failures", String.valueOf(fFail), new Color(220, 53, 69)));

        report2.add(pieChart, BorderLayout.CENTER);
        report2.add(report2KPIs, BorderLayout.EAST);
        contentPanel.add(report2);
        contentPanel.add(Box.createVerticalStrut(20));

        // --- SECTION 4: GRADE DISTRIBUTION ---
        JPanel report3 = new JPanel(new BorderLayout());
        report3.setBackground(Color.WHITE);
        report3.setBorder(BorderFactory.createTitledBorder("Report 3: Grade Distribution & Trends"));
        report3.setMaximumSize(new Dimension(2000, 300));
        report3.setPreferredSize(new Dimension(800, 250));

        JPanel gradeChart = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                String[] grades = {"A", "B", "C", "D", "F"};
                int totalG = gradeDist.values().stream().mapToInt(Integer::intValue).sum();
                if(totalG == 0) return;
                
                // Simple scaling max
                int maxCount = gradeDist.values().stream().mapToInt(v->v).max().orElse(1);

                int w = getWidth(); int h = getHeight();
                int barW = (w - 40) / 5;
                int maxH = h - 50;
                int x = 20;
                
                for(String gr : grades) {
                    int count = gradeDist.getOrDefault(gr, 0);
                    int barH = (int) (((double)count / maxCount) * maxH); 
                    
                    if(gr.equals("A")) g2.setColor(new Color(40, 167, 69));
                    else if(gr.equals("B")) g2.setColor(new Color(100, 149, 237));
                    else if(gr.equals("C")) g2.setColor(new Color(255, 193, 7));
                    else g2.setColor(new Color(220, 53, 69)); // D or F
                    
                    g2.fillRect(x, h - 30 - barH, barW - 10, barH);
                    
                    g2.setColor(Color.BLACK);
                    g2.drawString(gr, x + barW/2 - 5, h - 15);
                    if(barH > 0) g2.drawString(String.valueOf(count), x + barW/2 - 5, h - 35 - barH);
                    
                    x += barW;
                }
            }
        };
        gradeChart.setPreferredSize(new Dimension(400, 200));
        gradeChart.setBackground(Color.WHITE);

        JPanel report3KPIs = new JPanel(new GridLayout(2, 1));
        report3KPIs.setPreferredSize(new Dimension(250, 0));
        report3KPIs.setBackground(Color.WHITE);

        report3KPIs.add(createReportCard("Engagement Volume", String.valueOf(comments.size()) + " Interactions", new Color(106, 27, 154)));
        report3KPIs.add(createReportCard("Curriculum Volume", assessments.size() + " Assessments", new Color(0, 150, 136)));

        report3.add(gradeChart, BorderLayout.CENTER);
        report3.add(report3KPIs, BorderLayout.EAST);
        contentPanel.add(report3);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        wrapper.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(wrapper, BorderLayout.CENTER);
        
        panel.revalidate();
        panel.repaint();
    }

    private JPanel createReportCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230,230,230), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel t = new JLabel(title);
        t.setFont(new Font("Arial", Font.BOLD, 11));
        t.setForeground(Color.GRAY);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Arial", Font.BOLD, 20));
        v.setForeground(color);
        
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }

    // ==========================================
    // TAB 4: MY PROFILE
    // ==========================================
    private JPanel createProfilePanel() {
        JPanel mainContainer = new JPanel(new GridBagLayout());
        mainContainer.setBackground(new Color(240, 242, 245));

        JPanel cardObj = new JPanel();
        cardObj.setLayout(new BoxLayout(cardObj, BoxLayout.Y_AXIS));
        cardObj.setBackground(Color.WHITE);
        cardObj.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(0, 0, 20, 0)
        ));
        cardObj.setPreferredSize(new Dimension(500, 600));
        
        JPanel headerBanner = new JPanel(new BorderLayout());
        headerBanner.setBackground(new Color(70, 130, 180));
        headerBanner.setPreferredSize(new Dimension(500, 130));
        
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE); g2.fillOval(10, 10, 100, 100);
                g2.setColor(new Color(70, 130, 180)); g2.fillOval(15, 15, 90, 90);
                g2.setColor(Color.WHITE); g2.setFont(new Font("Arial", Font.BOLD, 40));
                String initials = leader.getName().length() > 0 ? leader.getName().substring(0, 1).toUpperCase() : "L";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (120 - fm.stringWidth(initials)) / 2, ((120 - fm.getHeight()) / 2) + fm.getAscent());
            }
        };
        avatarPanel.setPreferredSize(new Dimension(120, 120));
        avatarPanel.setOpaque(false);
        
        JPanel avatarWrapper = new JPanel(new GridBagLayout());
        avatarWrapper.setBackground(new Color(60, 179, 113)); 
        avatarWrapper.add(avatarPanel);
        headerBanner.add(avatarWrapper, BorderLayout.CENTER);
        cardObj.add(headerBanner);

        JPanel detailsPanel = new JPanel(new GridLayout(6, 1, 10, 15));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        addModernInfoRow(detailsPanel, "FULL NAME", leader.getName());
        addModernInfoRow(detailsPanel, "ROLE", "Academic Leader");
        addModernInfoRow(detailsPanel, "USER ID", leader.getId());
        addModernInfoRow(detailsPanel, "EMAIL ADDRESS", leader.getEmail());
        addModernInfoRow(detailsPanel, "PHONE NUMBER", leader.getPhone());
        
        cardObj.add(detailsPanel);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton editProfileBtn = createStyledButton("Edit My Profile", new Color(60, 179, 113));
        editProfileBtn.setPreferredSize(new Dimension(180, 40));
        editProfileBtn.addActionListener(e -> openEditProfileDialog()); 

        JButton logoutBtn = createStyledButton("Logout", new Color(220, 53, 69));
        logoutBtn.setPreferredSize(new Dimension(120, 40));
        logoutBtn.addActionListener(e -> { dispose(); new MainFrame().setVisible(true); });

        buttonPanel.add(editProfileBtn);
        buttonPanel.add(logoutBtn);
        cardObj.add(Box.createVerticalGlue());
        cardObj.add(buttonPanel);
        mainContainer.add(cardObj);
        return mainContainer;
    }

    // ==========================================
    // HELPERS
    // ==========================================

    private void openEditProfileDialog() {
        JDialog dialog = new JDialog(this, "Edit My Profile", true);
        dialog.setSize(500, 550); // Matches Admin dialog size roughly
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(245, 245, 245)); // Admin gray background
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Components
        JTextField idField = new JTextField(leader.getId());
        idField.setEditable(false);
        idField.setBackground(Color.LIGHT_GRAY);
        
        JTextField userField = new JTextField(leader.getUsername());
        JPasswordField passField = new JPasswordField(leader.getPassword());
        JTextField nameField = new JTextField(leader.getName());
        JTextField emailField = new JTextField(leader.getEmail());
        JTextField phoneField = new JTextField(leader.getPhone());
        JTextField ageField = new JTextField(String.valueOf(leader.getAge()));
        
        // Layout Adding using the styled helper
        int row = 0;
        addFormRow(formPanel, gbc, row++, "User ID (Read-only):", idField);
        addFormRow(formPanel, gbc, row++, "Username:", userField);
        addFormRow(formPanel, gbc, row++, "Password:", passField);
        addFormRow(formPanel, gbc, row++, "Full Name:", nameField);
        addFormRow(formPanel, gbc, row++, "Email:", emailField);
        addFormRow(formPanel, gbc, row++, "Phone:", phoneField);
        addFormRow(formPanel, gbc, row++, "Age:", ageField);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(new Color(245, 245, 245));
        
        JButton saveBtn = createStyledButton("Save Changes", new Color(60, 179, 113));
        JButton cancelBtn = createStyledButton("Cancel", new Color(220, 53, 69));

        saveBtn.addActionListener(e -> {
             String user = userField.getText().trim();
             String pass = new String(passField.getPassword()).trim();
             String name = nameField.getText().trim();
             String email = emailField.getText().trim();
             String phone = phoneField.getText().trim();

             if(user.isEmpty() || pass.isEmpty() || name.isEmpty()) {
                 showError("Username, Password, and Name cannot be empty."); return;
             }

             if (!pass.matches("^(?=.*[0-9])(?=.*[a-zA-Z])[^,]{6,}$")) {
                 showError("Password must contain at least 6 characters, include both letters and numbers, and no commas.");
                 return;
             }

             if (!name.matches("^[a-zA-Z .'-]+$")) {
                 showError("Name contains invalid characters (Allowed: Letters, spaces, '.', '-', ''').");
                 return;
             }

             if (!phone.matches("\\d{10,11}")) { 
                 showError("Phone must be 10-11 digits without hyphens."); return;
             }
     
             if (!java.util.regex.Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matcher(email).matches()) {
                 showError("Invalid Email Format."); return;
             }

            // Update Object
            leader.setUsername(user);
            leader.setPassword(pass);
            leader.setName(name);
            leader.setEmail(email);
            leader.setPhone(phone);
            try { leader.setAge(Integer.parseInt(ageField.getText())); } catch(Exception ex) {}

            // Update File
            List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
            List<String> newLines = new ArrayList<>();
            for(String[] u : allUsers) {
                if(u[0].equals(leader.getId())) {
                    String extra = (u.length > 9) ? u[9] : "NONE";
                    String line = String.format("%s,%s,%s,%s,%s,%s,%s,%d,%s,%s",
                        leader.getId(), leader.getUsername(), leader.getPassword(), 
                        leader.getName(), leader.getGender(), leader.getEmail(), 
                        leader.getPhone(), leader.getAge(), leader.getRole(), extra);
                    newLines.add(line);
                } else {
                    newLines.add(String.join(",", u));
                }
            }
            DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully!");
            dialog.dispose();
            
            // Refresh Tabs
            tabbedPane.setComponentAt(3, createProfilePanel());
            // Header might need restart to update, or we can update label here manually
            setTitle("Academic Dashboard - " + leader.getName());
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // Styled row helper matching AdminDashboard
    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        comp.setPreferredSize(new Dimension(200, 30));
        panel.add(comp, gbc);
    }

    private void refreshModuleList() {
        moduleMasterList = DataManager.readData(DataManager.MODULES_FILE);
    }

    private void updateModuleTable() {
        if(moduleMasterList == null) return;
        List<String[]> filtered = new ArrayList<>();
        
        for(String[] r : moduleMasterList) {
            String code = r[0];
            String name = (r.length > 1) ? r[1] : "";
            // Handle different file formats (3 cols vs 4 cols)
            String desc = (r.length > 3) ? r[2] : "-"; 
            String creat = (r.length > 3) ? r[3] : (r.length > 2 ? r[2] : "Unknown");
            if(r.length == 3) { desc = "-"; creat = r[2]; } 
            
            filtered.add(new String[]{code, name, desc, creat});
        }

        String q = currentModSearchText.toLowerCase();
        if(!q.isEmpty()) {
            filtered = filtered.stream().filter(r -> r[0].toLowerCase().contains(q) || r[1].toLowerCase().contains(q)).collect(Collectors.toList());
        }

        Comparator<String[]> comp = currentModSort.equals("Code (Asc)") 
            ? Comparator.comparing(r -> r[0]) 
            : Comparator.comparing(r -> r[1]);
        filtered.sort(comp);

        moduleModel.setRowCount(0);
        for(String[] r : filtered) moduleModel.addRow(r);
        moduleStatusLabel.setText("Total Modules: " + filtered.size());
    }

    private void refreshLecturerList() {
        lecturerMasterList = DataManager.readData(DataManager.USERS_FILE).stream()
            .filter(u -> u.length >= 9 && u[8].equals("Lecturer"))
            .collect(Collectors.toList());
    }

    private void updateAllocTable() {
        if(lecturerMasterList == null) return;
        List<String[]> display = new ArrayList<>();
        
        for(String[] u : lecturerMasterList) {
            String mod = (u.length > 9 && !u[9].equals("NONE")) ? u[9] : "NONE";
            display.add(new String[]{u[0], u[3], mod});
        }

        String q = currentAllocSearchText.toLowerCase();
        if(!q.isEmpty()) {
            display = display.stream().filter(row -> row[1].toLowerCase().contains(q) || row[2].toLowerCase().contains(q)).collect(Collectors.toList());
        }

        Comparator<String[]> comp = currentAllocSort.contains("Name") ? Comparator.comparing(r -> r[1]) : Comparator.comparing(r -> r[0]);
        display.sort(comp);

        allocationModel.setRowCount(0);
        for(String[] r : display) allocationModel.addRow(r);
        allocStatusLabel.setText("Total Lecturers: " + display.size());
    }

    private void updateLecturerModule(String lectId, String moduleCode) {
        List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
        List<String> newLines = new ArrayList<>();
        
        for(String[] u : allUsers) {
            if(u[0].equals(lectId)) {
                List<String> list = new ArrayList<>(Arrays.asList(u));
                while(list.size() <= 9) list.add("NONE");
                list.set(9, moduleCode);
                newLines.add(String.join(",", list));
            } else { newLines.add(String.join(",", u)); }
        }
        DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
    }

    private void loadModulesIntoBox(JComboBox<String> box) {
        box.removeAllItems();
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);
        for(String[] m : modules) {
            if(m.length >= 2) box.addItem(m[0] + ": " + m[1]);
        }
    }

    private JPanel createSearchAndFilterPanel(JTextField searchField, Runnable onSearch, 
                                            JButton filterBtn, Runnable onFilter, 
                                            JButton sortBtn, Runnable onSort, 
                                            Runnable onClear) {
        JPanel container = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        container.setBackground(new Color(245, 245, 245));
        container.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        if(sortBtn != null) { sortBtn.addActionListener(e -> onSort.run()); container.add(sortBtn); }
        container.add(new JLabel("  "));

        searchField.setPreferredSize(new Dimension(200, 30));
        JButton searchBtn = createStyledButton("Search", new Color(225, 190, 231));
        searchBtn.setForeground(new Color(106, 27, 154));
        searchBtn.addActionListener(e -> onSearch.run());

        JButton clearBtn = createStyledButton("Clear", new Color(255, 205, 210));
        clearBtn.setForeground(new Color(198, 40, 40));
        clearBtn.addActionListener(e -> onClear.run());

        container.add(searchField); container.add(searchBtn); container.add(clearBtn);
        return container;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }
    
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private void addModernInfoRow(JPanel panel, String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Arial", Font.BOLD, 10)); lbl.setForeground(Color.GRAY);
        JLabel val = new JLabel(value); val.setFont(new Font("Arial", Font.PLAIN, 16)); val.setForeground(Color.DARK_GRAY);
        row.add(lbl, BorderLayout.NORTH); row.add(val, BorderLayout.CENTER);
        row.add(new JSeparator(SwingConstants.HORIZONTAL), BorderLayout.SOUTH);
        panel.add(row);
    }
}