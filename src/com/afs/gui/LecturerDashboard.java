package com.afs.gui;

import com.afs.core.DataManager;
import com.afs.model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.time.LocalDate;

public class LecturerDashboard extends JFrame {
    private Lecturer lecturer;
    private JTabbedPane tabbedPane;

    // --- State: Assessments ---
    private List<String[]> assessmentList = new ArrayList<>();
    private DefaultTableModel assessModel;
    private String currentAssessSearch = "";
    private String currentAssessFilter = "All Types";
    private String currentAssessSort = "ID (Asc)";
    private JLabel assessmentStatusLabel; 

    // --- State: Grading ---
    private List<String[]> gradingMasterList = new ArrayList<>(); // Stores {ID, Name, Submitted?, Marks, Grade, Feedback}
    private DefaultTableModel gradingModel;
    private String currentGradingSearch = "";
    private String currentGradingSort = "Name (A-Z)";
    private JLabel gradingStatusLabel;
    private double currentMaxMarks = 100.0; // Dynamic max marks for validation

    // --- State: Feedback ---
    private List<String[]> feedbackMasterList = new ArrayList<>();
    private DefaultTableModel feedbackModel;
    private String currentFeedSearch = "";
    private String currentFeedSort = "Latest (Default)";
    private JLabel feedbackStatusLabel;

    public LecturerDashboard(Lecturer lecturer) {
        this.lecturer = lecturer;
        setTitle("Lecturer Dashboard - " + lecturer.getName());
        setSize(1200, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. Header (Modern Blue Theme)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(100, 149, 237)); // Cornflower Blue

        JLabel titleLabel = new JLabel(" Lecturer Hub", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userInfoPanel.setOpaque(false);
        userInfoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 10));
        
        JLabel userLabel = new JLabel("Logged in as: " + lecturer.getName() + " (Lecturer)");
        userLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        userLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userLabel);
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(userInfoPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Data Pre-load
        refreshAssessmentList();

        // 3. Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        tabbedPane.addTab("Design Assessments", createDesignPanel());
        tabbedPane.addTab("Grading & Submissions", createGradingPanel());
        tabbedPane.addTab("Student Feedback", createFeedbackPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: DESIGN ASSESSMENTS
    // ==========================================
    private JPanel createDesignPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // A. Top Container (Management + Toolbar)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // 1. Management Block
        JPanel createPanel = new JPanel(new GridBagLayout());
        createPanel.setBorder(BorderFactory.createTitledBorder("Manage Assessments"));
        createPanel.setBackground(new Color(245, 245, 245));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Components
        JComboBox<String> moduleBox = new JComboBox<>();
        JComboBox<String> classBox = new JComboBox<>();
        JTextField nameField = new JTextField(15);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Quiz", "Assignment", "Project", "Final Exam"});
        JTextField marksField = new JTextField(5);

        JButton createBtn = createStyledButton("Create", new Color(60, 179, 113));
        JButton editBtn = createStyledButton("Edit Selected", new Color(70, 130, 180));
        JButton deleteBtn = createStyledButton("Delete Selected", new Color(220, 53, 69));

        // -- Layout Row 1 --
        gbc.gridy = 0;
        gbc.gridx = 0; createPanel.add(new JLabel("Module:"), gbc);
        gbc.gridx = 1; createPanel.add(moduleBox, gbc);
        gbc.gridx = 2; createPanel.add(new JLabel("Class:"), gbc);
        gbc.gridx = 3; createPanel.add(classBox, gbc);
        gbc.gridx = 4; createPanel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 5; createPanel.add(typeBox, gbc);

        // -- Layout Row 2 --
        gbc.gridy = 1;
        gbc.gridx = 0; createPanel.add(new JLabel("Assessment Name:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; createPanel.add(nameField, gbc);
        gbc.gridwidth = 1; 
        
        gbc.gridx = 4; createPanel.add(new JLabel("Max Marks:"), gbc);
        gbc.gridx = 5; createPanel.add(marksField, gbc);

        // -- Layout Row 3 (Buttons) --
        gbc.gridy = 2; gbc.gridx = 0; gbc.gridwidth = 6; 
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(createBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        createPanel.add(btnPanel, gbc);

        topContainer.add(createPanel);
        topContainer.add(Box.createVerticalStrut(10));

        // 2. Toolbar (Search, Filter, Sort, Clear)
        JTextField searchField = new JTextField(20);
        JButton filterBtn = createStyledButton("Filter: All Types", new Color(187, 222, 251));
        filterBtn.setForeground(new Color(25, 118, 210));
        JButton sortBtn = createStyledButton("Sort: ID (Asc)", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> { currentAssessSearch = searchField.getText().trim(); updateAssessmentTable(); };
        
        Runnable onFilter = () -> {
             String[] types = {"All Types", "Quiz", "Assignment", "Project", "Final Exam"};
             String c = (String) JOptionPane.showInputDialog(this, "Filter by Type:", "Filter", JOptionPane.QUESTION_MESSAGE, null, types, currentAssessFilter);
             if(c != null) { currentAssessFilter = c; filterBtn.setText("Filter: " + c); updateAssessmentTable(); }
        };

        Runnable onSort = () -> {
            String[] criteria = {"ID (Asc)", "Name (A-Z)", "Marks (Low-High)"};
            String c = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort", JOptionPane.QUESTION_MESSAGE, null, criteria, currentAssessSort);
            if(c != null) { currentAssessSort = c; sortBtn.setText("Sort: " + c); updateAssessmentTable(); }
        };
        
        Runnable onClear = () -> {
            searchField.setText(""); currentAssessSearch = "";
            currentAssessFilter = "All Types"; filterBtn.setText("Filter: All Types");
            currentAssessSort = "ID (Asc)"; sortBtn.setText("Sort: ID (Asc)");
            updateAssessmentTable();
        };

        JPanel toolbar = createSearchAndFilterPanel(searchField, onSearch, filterBtn, onFilter, sortBtn, onSort, onClear);
        topContainer.add(toolbar);
        
        panel.add(topContainer, BorderLayout.NORTH);

        // B. Table
        assessModel = new DefaultTableModel(new String[]{"ID", "Module", "Class", "Name", "Type", "Max Marks", "Creator"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(assessModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setGridColor(Color.LIGHT_GRAY);
        table.setShowGrid(true);
        // Column Widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60); 
        table.getColumnModel().getColumn(6).setPreferredWidth(80);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // C. Status Bar
        assessmentStatusLabel = new JLabel("Total Assessments: 0");
        assessmentStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(assessmentStatusLabel, BorderLayout.SOUTH);

        // --- Logic ---
        loadModulesAndClasses(moduleBox, classBox);

        moduleBox.addActionListener(e -> {
            if (moduleBox.getSelectedItem() != null) {
                String selected = (String) moduleBox.getSelectedItem();
                String code = selected.contains(":") ? selected.split(":")[0] : selected;
                syncClassDropdown(code, classBox);
            }
        });

        createBtn.addActionListener(e -> {
            if(moduleBox.getSelectedItem() == null || nameField.getText().isEmpty() || marksField.getText().isEmpty()) {
                showError("Please fill all fields."); return;
            }
            try { if(Double.parseDouble(marksField.getText()) <= 0) throw new NumberFormatException(); } 
            catch(Exception ex) { showError("Marks must be positive."); return; }

            String modCode = ((String)moduleBox.getSelectedItem()).split(":")[0];
            String line = generateAssessmentID() + "," + modCode + "," + nameField.getText() + "," + typeBox.getSelectedItem() + "," + marksField.getText() + "," + lecturer.getId();
            DataManager.appendData(DataManager.ASSESSMENTS_FILE, line);
            refreshAssessmentList(); updateAssessmentTable();
            JOptionPane.showMessageDialog(this, "Created Assessment!");
            nameField.setText("");
            marksField.setText("");
        });
        
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { showError("Select an assessment."); return; }
            
            // Validation: Only edit your own
            String creator = (String) assessModel.getValueAt(row, 6);
            if(!creator.equals(lecturer.getId())) {
                showError("You can only edit assessments created by you (" + lecturer.getId() + ").");
                return;
            }
            
            openEditAssessmentDialog((String)assessModel.getValueAt(row, 0));
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { showError("Select an assessment."); return; }
            
            // Validation: Only delete your own
            String creator = (String) assessModel.getValueAt(row, 6);
            if(!creator.equals(lecturer.getId())) {
                showError("You can only delete assessments created by you (" + lecturer.getId() + ").");
                return;
            }
            
            String aid = (String) assessModel.getValueAt(row, 0);
            if(JOptionPane.showConfirmDialog(this, "Delete " + aid + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                List<String> keep = new ArrayList<>();
                for(String[] a : assessmentList) if(!a[0].equals(aid)) keep.add(String.join(",", a));
                DataManager.overwriteFile(DataManager.ASSESSMENTS_FILE, keep);
                refreshAssessmentList(); updateAssessmentTable();
            }
        });

        updateAssessmentTable();
        return panel;
    }

    // ==========================================
    // TAB 2: GRADING & EXAM DATA
    // ==========================================
    private JPanel createGradingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Top Container: Controls + Toolbar
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // A. Grading Controls Panel
        JPanel controlsPanel = new JPanel(new GridBagLayout());
        controlsPanel.setBorder(BorderFactory.createTitledBorder("Grading Controls"));
        controlsPanel.setBackground(new Color(245, 245, 245));
        
        JComboBox<String> modFilter = new JComboBox<>();
        JComboBox<String> assessFilter = new JComboBox<>();
        JTextField marksIn = new JTextField(5);
        JTextField feedIn = new JTextField(20);
        JButton saveBtn = createStyledButton("Save Grade", new Color(60, 179, 113));
        JButton toggleSubmitBtn = createStyledButton("Toggle Submitted Status", new Color(70, 130, 180));
        JLabel maxMarksLabel = new JLabel("(Max: --)");
        maxMarksLabel.setForeground(Color.GRAY);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: Selection
        gbc.gridy = 0; 
        gbc.gridx = 0; controlsPanel.add(new JLabel("Module:"), gbc);
        gbc.gridx = 1; controlsPanel.add(modFilter, gbc);
        gbc.gridx = 2; controlsPanel.add(new JLabel("Assessment:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 3; controlsPanel.add(assessFilter, gbc);
        gbc.gridwidth = 1;

        // Row 2: Operation
        gbc.gridy = 1; 
        gbc.gridx = 0; controlsPanel.add(new JLabel("Marks:"), gbc);
        
        JPanel marksPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        marksPanel.setOpaque(false);
        marksPanel.add(marksIn);
        marksPanel.add(new JLabel(" "));
        marksPanel.add(maxMarksLabel);
        
        gbc.gridx = 1; controlsPanel.add(marksPanel, gbc);
        gbc.gridx = 2; controlsPanel.add(new JLabel("Feedback (Opt):"), gbc);
        gbc.gridx = 3; controlsPanel.add(feedIn, gbc);
        gbc.gridx = 4; controlsPanel.add(saveBtn, gbc);
        gbc.gridx = 5; controlsPanel.add(toggleSubmitBtn, gbc);

        topContainer.add(controlsPanel);
        topContainer.add(Box.createVerticalStrut(10));

        // B. Search/Sort Toolbar
        JTextField searchField = new JTextField(20);
        JButton sortBtn = createStyledButton("Sort: Name (A-Z)", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> { currentGradingSearch = searchField.getText().trim(); updateGradingTable(); };
        Runnable onSort = () -> {
            String[] criteria = {"Name (A-Z)", "ID (Asc)", "Marks (High-Low)"};
            String c = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort", JOptionPane.QUESTION_MESSAGE, null, criteria, currentGradingSort);
            if(c != null) { currentGradingSort = c; sortBtn.setText("Sort: " + c); updateGradingTable(); }
        };
        Runnable onClear = () -> {
            searchField.setText(""); currentGradingSearch = "";
            currentGradingSort = "Name (A-Z)"; sortBtn.setText("Sort: Name (A-Z)");
            updateGradingTable();
        };

        JPanel toolbar = createSearchAndFilterPanel(searchField, onSearch, null, null, sortBtn, onSort, onClear);
        topContainer.add(toolbar);

        panel.add(topContainer, BorderLayout.NORTH);

        // 2. Grading Table
        gradingModel = new DefaultTableModel(new String[]{"Student ID", "Name", "Submitted?", "Marks", "Grade", "Feedback"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; } 
        };
        JTable table = new JTable(gradingModel);
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setGridColor(Color.LIGHT_GRAY);
        table.setShowGrid(true);

        // Status Renderer
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
             @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean isSel, boolean hasFoc, int r, int c) {
                 Component comp = super.getTableCellRendererComponent(t, v, isSel, hasFoc, r, c);
                 setHorizontalAlignment(CENTER);
                 if(v != null && v.toString().equals("YES")) { setForeground(new Color(40, 167, 69)); setText("✔ YES"); }
                 else { setForeground(Color.RED); setText("✖ NO"); }
                 return comp;
             }
        });
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        // 3. Status Bar
        gradingStatusLabel = new JLabel("Total Students: 0");
        gradingStatusLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        panel.add(gradingStatusLabel, BorderLayout.SOUTH);

        // --- Logic ---
        
        loadAssignedModules(modFilter);

        modFilter.addActionListener(e -> {
            assessFilter.removeAllItems();
            String sel = (String) modFilter.getSelectedItem();
            if(sel != null) {
                String modID = sel.split(":")[0];
                for(String[] a : assessmentList) {
                    if(a.length > 2 && a[1].equals(modID)) assessFilter.addItem(a[0] + ": " + a[2]); 
                }
                if(assessFilter.getItemCount() > 0) assessFilter.setSelectedIndex(0);
            }
        });

        assessFilter.addActionListener(e -> {
            if(modFilter.getSelectedItem() != null && assessFilter.getSelectedItem() != null) {
                 String modID = ((String) modFilter.getSelectedItem()).split(":")[0];
                 String assessInfo = (String) assessFilter.getSelectedItem();
                 String assessID = assessInfo.split(":")[0];
                 
                 // Find Max Marks for Validation
                 currentMaxMarks = 100.0;
                 for(String[] a : assessmentList) {
                     if(a[0].equals(assessID)) {
                         try { currentMaxMarks = Double.parseDouble(a[4]); } catch(Exception ex){}
                         break;
                     }
                 }
                 maxMarksLabel.setText("(Max: " + currentMaxMarks + ")");
                 loadGradingData(modID, assessID);
            }
        });
        
        if(modFilter.getItemCount() > 0) modFilter.setSelectedIndex(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                String m = (String) gradingModel.getValueAt(table.getSelectedRow(), 3);
                String f = (String) gradingModel.getValueAt(table.getSelectedRow(), 5);
                marksIn.setText(m.equals("-") ? "" : m);
                feedIn.setText(f.equals("-") ? "" : f);
            }
        });

        // Save Grade Logic
        saveBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1 || assessFilter.getSelectedItem() == null) { showError("Select a student to grade."); return; }
            
            String sid = (String) gradingModel.getValueAt(row, 0);
            String modID = ((String) modFilter.getSelectedItem()).split(":")[0];
            String assessID = ((String) assessFilter.getSelectedItem()).split(":")[0];
            String mk = marksIn.getText().trim();
            String fd = feedIn.getText().trim();
            if(fd.isEmpty()) fd = "-";

            if(mk.isEmpty()) { showError("Enter marks."); return; }
            double marksVal;
            try {
                 marksVal = Double.parseDouble(mk);
                 if(marksVal < 0) throw new Exception();
                 if(marksVal > currentMaxMarks) {
                     showError("Marks cannot exceed Max Marks (" + currentMaxMarks + ").");
                     return;
                 }
            } catch(Exception ex) { showError("Invalid Marks."); return; }
            
            // Percentage Logic: Marks / Max * 100
            double percentage = (marksVal / currentMaxMarks) * 100.0;
            String grade = calculateGrade(percentage);
            
            String line = sid + "," + modID + "," + assessID + "," + mk + "," + grade + "," + fd;
            
            List<String[]> currentResults = DataManager.readData(DataManager.RESULTS_FILE);
            List<String> newRes = new ArrayList<>();
            for(String[] r : currentResults) {
                if(!(r.length > 2 && r[0].equals(sid) && r[2].equals(assessID))) {
                    newRes.add(String.join(",", r));
                }
            }
            newRes.add(line);
            DataManager.overwriteFile(DataManager.RESULTS_FILE, newRes);
            
            loadGradingData(modID, assessID);
            JOptionPane.showMessageDialog(this, "Grade Saved!");
        });

        toggleSubmitBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { showError("Select a student."); return; }
            
            String sid = (String) gradingModel.getValueAt(row, 0);
            String sName = (String) gradingModel.getValueAt(row, 1);
            String assessID = ((String) assessFilter.getSelectedItem()).split(":")[0];
            String modID = ((String) modFilter.getSelectedItem()).split(":")[0];

            int confirm = JOptionPane.showConfirmDialog(this, "Toggle submission status for " + sName + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                // FIXED: Use centralized path constant
                List<String[]> subs = DataManager.readData(DataManager.SUBMISSIONS_FILE);
                List<String> newSubs = new ArrayList<>();
                boolean found = false;

                for(String[] s : subs) {
                    if(s.length >= 2 && s[0].equals(assessID) && s[1].equals(sid)) {
                        found = true; 
                    } else {
                        newSubs.add(String.join(",", s));
                    }
                }

                if(!found) {
                    newSubs.add(assessID + "," + sid + "," + LocalDate.now() + ",Submitted");
                }
                
                // FIXED: Use centralized path constant
                DataManager.overwriteFile(DataManager.SUBMISSIONS_FILE, newSubs);
                loadGradingData(modID, assessID);
            }
        });

        return panel;
    }

    // ==========================================
    // TAB 3: STUDENT FEEDBACK (OVERHAULED)
    // ==========================================
    private JPanel createFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // === LEFT SIDE: Student List Table ===
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("Student List"));
        
        // 1. Search Toolbar (Standardized)
        JTextField searchField = new JTextField(12);

        DefaultTableModel studentListModel = new DefaultTableModel(new String[]{"ID", "Name", "Msgs", "Pending"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        // Helper to reload Left List
        Runnable loadList = () -> {
            studentListModel.setRowCount(0);
            // FIXED: Use centralized path constant
            List<String[]> comments = DataManager.readData(DataManager.COMMENTS_FILE);
            List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
            
            // Map: StudentID -> {Total, Pending}
            Map<String, int[]> stats = new HashMap<>();
            
            for(String[] c : comments) {
                if(c.length >= 3 && c[0].equals(lecturer.getId())) {
                    String sid = c[1];
                    stats.putIfAbsent(sid, new int[]{0,0});
                    stats.get(sid)[0]++; // Total increment
                    // Assuming reply is index 3. If missing or "-" or empty, it's pending.
                    boolean hasReply = (c.length > 3 && !c[3].equals("-") && !c[3].trim().isEmpty());
                    if(!hasReply) stats.get(sid)[1]++;
                }
            }
            
            String q = searchField.getText().toLowerCase();
            
            for(String sid : stats.keySet()) {
                String sName = "Unknown";
                for(String[] u : users) if(u[0].equals(sid)) { sName = u[3]; break; }
                
                if(q.isEmpty() || sid.toLowerCase().contains(q) || sName.toLowerCase().contains(q)) {
                    studentListModel.addRow(new Object[]{
                        sid, sName, stats.get(sid)[0], stats.get(sid)[1]
                    });
                }
            }
        };

        // Standard Search Toolbar
        Runnable onSearch = loadList::run;
        Runnable onClear = () -> { searchField.setText(""); loadList.run(); };
        JPanel searchBar = createSearchAndFilterPanel(searchField, onSearch, null, null, null, null, onClear);
        listPanel.add(searchBar, BorderLayout.NORTH);

        
        JTable studentTable = new JTable(studentListModel);
        studentTable.setRowHeight(25);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(40);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(55);
        
        // Red renderer for Pending count
        studentTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
             @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                 Component com = super.getTableCellRendererComponent(t, v, s, f, r, c);
                 if(Integer.parseInt(v.toString()) > 0) {
                     setForeground(Color.RED); setFont(getFont().deriveFont(Font.BOLD));
                 } else { setForeground(Color.GRAY); }
                 setHorizontalAlignment(JLabel.CENTER);
                 return com;
             }
        });

        listPanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        JButton refreshBtn = createStyledButton("Refresh List", new Color(100, 149, 237));
        listPanel.add(refreshBtn, BorderLayout.SOUTH);

        // === RIGHT SIDE: Chat Thread ===
        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBorder(BorderFactory.createTitledBorder("Conversation"));
        
        // Container for bubbles
        JPanel bubbleContainer = new JPanel();
        bubbleContainer.setLayout(new BoxLayout(bubbleContainer, BoxLayout.Y_AXIS));
        bubbleContainer.setBackground(Color.WHITE);
        JScrollPane chatScroll = new JScrollPane(bubbleContainer);
        chatScroll.getVerticalScrollBar().setUnitIncrement(16);
        chatPanel.add(chatScroll, BorderLayout.CENTER);
        
        // Info/Placeholder
        JLabel selectionInfo = new JLabel("Select a student from the list to view feedback.", SwingConstants.CENTER);
        selectionInfo.setForeground(Color.GRAY);
        bubbleContainer.add(selectionInfo); // Initial View

        // Split Pane Logic
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listPanel, chatPanel);
        split.setDividerLocation(360);
        panel.add(split, BorderLayout.CENTER);

        // --- Logic & Helpers ---

        // Recursive consumer reference trick
        final java.util.function.Consumer[] loadChatRef = new java.util.function.Consumer[1];
        
        // Loader for Right Side (Takes Student ID)
        loadChatRef[0] = (sidObj) -> {
            String sid = (String) sidObj;
            bubbleContainer.removeAll();
            // FIXED: Use centralized path constant
            List<String[]> comments = DataManager.readData(DataManager.COMMENTS_FILE);
            
            boolean hasMsg = false;
            for(String[] c : comments) {
                if(c.length >= 3 && c[0].equals(lecturer.getId()) && c[1].equals(sid)) {
                    hasMsg = true;
                    String msg = c[2];
                    String reply = (c.length > 3) ? c[3] : "";
                    
                    // Create Ticket Bubble
                    JPanel ticket = new JPanel(new BorderLayout());
                    ticket.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY), 
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                    ));
                    ticket.setBackground(new Color(250, 250, 250));
                    ticket.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250)); // cap height
                    
                    // Student Part
                    JLabel sHeader = new JLabel("Student (" + sid + "):");
                    sHeader.setFont(new Font("Arial", Font.BOLD, 12));
                    JTextArea sText = new JTextArea(msg);
                    sText.setLineWrap(true); sText.setWrapStyleWord(true);
                    sText.setEditable(false); sText.setOpaque(false);
                    
                    JPanel midP = new JPanel(new BorderLayout());
                    midP.setOpaque(false);
                    midP.add(sHeader, BorderLayout.NORTH);
                    midP.add(sText, BorderLayout.CENTER);
                    ticket.add(midP, BorderLayout.NORTH);
                    
                    // Lecturer Reply Part
                    JPanel replyAreaP = new JPanel(new BorderLayout(5, 5));
                    replyAreaP.setOpaque(false);
                    replyAreaP.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 0));
                    
                    if(reply == null || reply.equals("-") || reply.isEmpty()) {
                        // Show Input
                        JLabel lHead = new JLabel("Reply:");
                        lHead.setForeground(Color.BLUE);
                        JTextField input = new JTextField();
                        JButton send = createStyledButton("Send", new Color(60, 179, 113));
                        
                        send.addActionListener(ev -> {
                            if(input.getText().trim().isEmpty()) return;
                            // 1. Update Data
                            updateCommentReply(sid, msg, input.getText().trim());
                            
                            // 2. Refresh List Counts (Left)
                            loadList.run(); 
                            
                            // 3. Refresh Chat View (Right) - Realtime
                            loadChatRef[0].accept(sid);

                            JOptionPane.showMessageDialog(this, "Reply Sent!");
                        });
                        
                        replyAreaP.add(lHead, BorderLayout.WEST);
                        replyAreaP.add(input, BorderLayout.CENTER);
                        replyAreaP.add(send, BorderLayout.EAST);
                    } else {
                        // Show Answer
                        JLabel lHead = new JLabel("You: " + reply);
                        lHead.setFont(new Font("Arial", Font.BOLD, 12));
                        lHead.setForeground(new Color(0, 100, 0));
                        replyAreaP.add(lHead, BorderLayout.CENTER);
                    }
                    ticket.add(replyAreaP, BorderLayout.SOUTH);
                    
                    bubbleContainer.add(ticket);
                }
            }
            if(!hasMsg) bubbleContainer.add(new JLabel("No messages found."));
            bubbleContainer.revalidate();
            bubbleContainer.repaint();
        };

        // Events
        refreshBtn.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            String savedID = (selectedRow != -1) ? (String)studentTable.getValueAt(selectedRow, 0) : null;
            
            loadList.run();
            
            // Restore selection if possible
            if(savedID != null) {
                for(int i=0; i<studentTable.getRowCount(); i++) {
                    if(studentTable.getValueAt(i, 0).equals(savedID)) {
                        studentTable.setRowSelectionInterval(i, i);
                        // Do not reload chat here to avoid flicker unless necessary
                        break;
                    }
                }
            }
        });
        
        searchField.addActionListener(e -> loadList.run());

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && studentTable.getSelectedRow() != -1) {
                String sid = (String) studentTable.getValueAt(studentTable.getSelectedRow(), 0);
                loadChatRef[0].accept(sid);
            }
        });

        // Initialize
        loadList.run();

        return panel;
    }

    // ==========================================
    // TAB 4: PROFILE (Modern UI) - Copied from AdminDashboard
    // ==========================================
    private JPanel createProfilePanel() {
        // 1. Main Background
        JPanel mainContainer = new JPanel(new GridBagLayout());
        mainContainer.setBackground(new Color(240, 242, 245));

        // 2. The Profile "Card"
        JPanel cardObj = new JPanel();
        cardObj.setLayout(new BoxLayout(cardObj, BoxLayout.Y_AXIS));
        cardObj.setBackground(Color.WHITE);
        cardObj.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(0, 0, 20, 0)
        ));
        
        cardObj.setPreferredSize(new Dimension(500, 600));
        
        // 3. Header Banner
        JPanel headerBanner = new JPanel(new BorderLayout());
        headerBanner.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        headerBanner.setPreferredSize(new Dimension(500, 130));
        
        // 4. Avatar
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Circle BG
                g2.setColor(new Color(255, 255, 255));
                g2.fillOval(10, 10, 100, 100);
                g2.setColor(new Color(100, 149, 237));
                g2.fillOval(15, 15, 90, 90);
                
                // Initials
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 40));
                String initials = lecturer.getName().length() > 0 ? lecturer.getName().substring(0, 1).toUpperCase() : "L";
                FontMetrics fm = g2.getFontMetrics();
                int x = (120 - fm.stringWidth(initials)) / 2;
                int y = ((120 - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(initials, x, y);
            }
        };
        avatarPanel.setPreferredSize(new Dimension(120, 120));
        avatarPanel.setOpaque(false);
        
        // Wrapper for Centering Avatar
        JPanel avatarWrapper = new JPanel(new GridBagLayout());
        avatarWrapper.setBackground(new Color(100, 149, 237));
        avatarWrapper.add(avatarPanel);
        
        headerBanner.add(avatarWrapper, BorderLayout.CENTER);
        cardObj.add(headerBanner);

        // 5. User Details
        JPanel detailsPanel = new JPanel(new GridLayout(6, 1, 10, 15));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        addModernInfoRow(detailsPanel, "FULL NAME", lecturer.getName());
        addModernInfoRow(detailsPanel, "ROLE", "Lecturer");
        addModernInfoRow(detailsPanel, "USER ID", lecturer.getId());
        addModernInfoRow(detailsPanel, "EMAIL ADDRESS", lecturer.getEmail());
        addModernInfoRow(detailsPanel, "PHONE NUMBER", lecturer.getPhone());
        
        cardObj.add(detailsPanel);
        
        // 6. Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton editProfileBtn = createStyledButton("Edit My Profile", new Color(100, 149, 237));
        editProfileBtn.setPreferredSize(new Dimension(180, 40));
        editProfileBtn.addActionListener(e -> openEditProfileDialog());

        JButton logoutBtn = createStyledButton("Logout", new Color(220, 53, 69));
        logoutBtn.setPreferredSize(new Dimension(120, 40));
        logoutBtn.addActionListener(e -> {
            dispose();
            new MainFrame().setVisible(true);
        });

        buttonPanel.add(editProfileBtn);
        buttonPanel.add(logoutBtn);

        cardObj.add(Box.createVerticalGlue());
        cardObj.add(buttonPanel);

        mainContainer.add(cardObj);
        return mainContainer;
    }

    private void addModernInfoRow(JPanel panel, String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 10));
        lbl.setForeground(Color.GRAY);
        
        JLabel val = new JLabel(value);
        val.setFont(new Font("Arial", Font.PLAIN, 16));
        val.setForeground(Color.DARK_GRAY);
        
        row.add(lbl, BorderLayout.NORTH);
        row.add(val, BorderLayout.CENTER);
        row.add(new JSeparator(SwingConstants.HORIZONTAL), BorderLayout.SOUTH);
        
        panel.add(row);
    }

    private void openEditProfileDialog() {
         JDialog dialog = new JDialog(this, "Edit My Profile", true);
         dialog.setSize(450, 500);
         dialog.setLayout(new BorderLayout());
         dialog.setLocationRelativeTo(this);
         
         JPanel form = new JPanel(new GridBagLayout());
         form.setBackground(new Color(245, 245, 245));
         form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
         GridBagConstraints gbc = new GridBagConstraints();
         gbc.insets = new Insets(10, 5, 10, 5); gbc.fill = GridBagConstraints.HORIZONTAL;
         
         JTextField nameF = new JTextField(lecturer.getName(), 20);
         JPasswordField passF = new JPasswordField(lecturer.getPassword(), 20);
         JTextField emailF = new JTextField(lecturer.getEmail(), 20);
         JTextField phoneF = new JTextField(lecturer.getPhone(), 20);
         
         int y=0;
         addDialogRow(form, gbc, y++, "Full Name:", nameF);
         addDialogRow(form, gbc, y++, "Password:", passF);
         addDialogRow(form, gbc, y++, "Email:", emailF);
         addDialogRow(form, gbc, y++, "Phone:", phoneF);
         
         JButton save = createStyledButton("Save Changes", new Color(60, 179, 113));
         save.addActionListener(e -> {
             if(nameF.getText().isEmpty() || new String(passF.getPassword()).isEmpty()) {
                 showError("Name and Password cannot be empty."); return;
             }
             
             lecturer.setName(nameF.getText());
             lecturer.setPassword(new String(passF.getPassword()));
             lecturer.setEmail(emailF.getText());
             lecturer.setPhone(phoneF.getText());
             
             // Update File
             List<String[]> all = DataManager.readData(DataManager.USERS_FILE);
             List<String> newLines = new ArrayList<>();
             for(String[] u : all) {
                 if(u[0].equals(lecturer.getId())) {
                     String[] newU = Arrays.copyOf(u, u.length);
                     newU[2] = lecturer.getPassword();
                     newU[3] = lecturer.getName();
                     newU[5] = lecturer.getEmail();
                     newU[6] = lecturer.getPhone();
                     newLines.add(String.join(",", newU));
                 } else {
                     newLines.add(String.join(",", u));
                 }
             }
             DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
             JOptionPane.showMessageDialog(this, "Profile Updated!");
             
             // Refresh Profile Tab
             tabbedPane.setComponentAt(3, createProfilePanel());
             dialog.dispose();
         });
         
         JPanel btnP = new JPanel(); btnP.setBackground(new Color(245,245,245)); btnP.add(save);
         dialog.add(form, BorderLayout.CENTER);
         dialog.add(btnP, BorderLayout.SOUTH);
         dialog.setVisible(true);
    }

    private void openReplyDialog(String sid, String studentComment) {
        JDialog dialog = new JDialog(this, "Reply to Feedback", true);
        dialog.setSize(500, 400);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);
        
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.setBackground(new Color(245, 245, 245));

        // Original Comment Header
        JLabel lblOrig = new JLabel("Student Comment (" + sid + "):");
        lblOrig.setFont(new Font("Arial", Font.BOLD, 12));
        lblOrig.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea areaOrig = new JTextArea(studentComment);
        areaOrig.setRows(4);
        areaOrig.setLineWrap(true);
        areaOrig.setWrapStyleWord(true);
        areaOrig.setEditable(false);
        areaOrig.setBackground(new Color(230, 230, 230));
        areaOrig.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Reply Header
        JLabel lblReply = new JLabel("Your Reply:");
        lblReply.setFont(new Font("Arial", Font.BOLD, 12));
        lblReply.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea areaReply = new JTextArea();
        areaReply.setRows(6);
        areaReply.setLineWrap(true);
        areaReply.setWrapStyleWord(true);
        areaReply.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Adding to content
        content.add(lblOrig);
        content.add(Box.createVerticalStrut(5));
        content.add(new JScrollPane(areaOrig));
        content.add(Box.createVerticalStrut(15));
        content.add(lblReply);
        content.add(Box.createVerticalStrut(5));
        content.add(new JScrollPane(areaReply));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton sendBtn = createStyledButton("Send Reply", new Color(100, 149, 237));
        JButton cancelBtn = createStyledButton("Cancel", new Color(220, 53, 69));

        sendBtn.addActionListener(e -> {
            String r = areaReply.getText().trim();
            if(r.isEmpty()) { showError("Reply cannot be empty."); return; }
            updateCommentReply(sid, studentComment, r);
            refreshFeedbackList();
            updateFeedbackTable();
            JOptionPane.showMessageDialog(this, "Reply Sent!");
            dialog.dispose();
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(cancelBtn);
        btnPanel.add(sendBtn);

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ==========================================
    // HELPERS & LOGIC
    // ==========================================

    private void refreshAssessmentList() {
        assessmentList = DataManager.readData(DataManager.ASSESSMENTS_FILE);
    }
    
    private void updateAssessmentTable() {
        if(assessmentList == null) return;
        if(assessModel == null) return;

        assessModel.setRowCount(0);
        String q = (currentAssessSearch != null) ? currentAssessSearch.toLowerCase() : "";
        List<String[]> filtered = new ArrayList<>();

        // FIXED: Use centralized path constant
        List<String[]> allClasses = DataManager.readData(DataManager.CLASSES_FILE);
        List<String> myModules = lecturer.getAssignedModuleIDs();

        for(String[] a : assessmentList) {
            if(a.length >= 6 && myModules.contains(a[1])) {
                boolean matchesSearch = q.isEmpty() || a[2].toLowerCase().contains(q) || a[1].toLowerCase().contains(q);
                boolean matchesFilter = currentAssessFilter.equals("All Types") || a[3].equalsIgnoreCase(currentAssessFilter);

                if(matchesSearch && matchesFilter) {
                    String className = "No Class";
                    for(String[] c : allClasses) {
                        if(c.length >= 2 && c[1].equals(a[1])) { className = c[0]; break; }
                    }
                    filtered.add(new String[]{a[0], a[1], className, a[2], a[3], a[4], a[5]});
                }
            }
        }
        
        Comparator<String[]> comp;
        switch(currentAssessSort) {
            case "Name (A-Z)": comp = Comparator.comparing((String[] r) -> r[3]); break;
            case "Marks (Low-High)": comp = Comparator.comparing((String[] r) -> { try{return Double.parseDouble(r[5]);}catch(Exception e){return 0.0;} }); break;
            default: comp = Comparator.comparing((String[] r) -> r[0]); 
        }
        filtered.sort(comp);

        for(String[] row : filtered) assessModel.addRow(row);
        
        if (assessmentStatusLabel != null) {
            assessmentStatusLabel.setText("Total Assessments: " + assessModel.getRowCount());
        }
    }

    private void loadModulesAndClasses(JComboBox<String> modBox, JComboBox<String> clsBox) {
        modBox.removeAllItems();
        clsBox.removeAllItems();
        
        List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
        List<String> assignedMods = new ArrayList<>();
        
        for(String[] u : allUsers) {
            if(u.length > 0 && u[0].equals(lecturer.getId())) {
                 if(u.length > 9 && !u[9].equals("NONE")) {
                     assignedMods = Arrays.asList(u[9].split(";"));
                 }
                 break;
            }
        }
        if(assignedMods.isEmpty()) assignedMods = lecturer.getAssignedModuleIDs();

        List<String[]> allModules = DataManager.readData(DataManager.MODULES_FILE);
        
        for (String mCode : assignedMods) {
            if(mCode.equals("NONE") || mCode.trim().isEmpty()) continue;
            String displayName = mCode;
            for(String[] m : allModules) {
                if(m.length >= 2 && m[0].equals(mCode)) {
                    displayName = mCode + ": " + m[1];
                    break;
                }
            }
            modBox.addItem(displayName);
        }
        
        if(modBox.getItemCount() > 0) {
            modBox.setSelectedIndex(0);
            String firstVal = (String) modBox.getItemAt(0);
            syncClassDropdown(firstVal.split(":")[0], clsBox);
        } else {
            clsBox.addItem("N/A");
        }
    }

    private void syncClassDropdown(String modCode, JComboBox<String> clsBox) {
        clsBox.removeAllItems();
        // FIXED: Use centralized path constant
        List<String[]> allClasses = DataManager.readData(DataManager.CLASSES_FILE);
        boolean found = false;
        for(String[] c : allClasses) {
            if(c.length >= 2 && c[1].equals(modCode)) {
                clsBox.addItem(c[0]); found = true;
            }
        }
        if(!found) clsBox.addItem("No Class Linked");
    }

    private void loadAssignedModules(JComboBox<String> box) {
        box.removeAllItems();
        List<String> modules = lecturer.getAssignedModuleIDs();
        if(modules.isEmpty() || (modules.size() == 1 && modules.get(0).equals("NONE"))) return;
        for(String m : modules) { box.addItem(m + ": (Active)"); }
    }

    private void loadGradingData(String modCode, String assessID) {
        gradingMasterList.clear();
        if(modCode == null) return;

        List<String> classesForMod = new ArrayList<>();
        // FIXED: Use centralized path constant
        List<String[]> allClass = DataManager.readData(DataManager.CLASSES_FILE);
        for(String[] c : allClass) if(c.length >= 2 && c[1].equals(modCode)) classesForMod.add(c[0]);

        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        // FIXED: Use centralized path constant
        List<String[]> submissions = DataManager.readData(DataManager.SUBMISSIONS_FILE); 
        List<String[]> results = DataManager.readData(DataManager.RESULTS_FILE);

        for(String[] u : users) {
             if(u.length >= 9 && u[8].equals("Student")) {
                 String enrolled = (u.length > 9) ? u[9] : "";
                 boolean inClass = classesForMod.stream().anyMatch(s -> enrolled.contains(s));
                 
                 if(inClass) {
                     String status = "NO";
                     for(String[] s : submissions) {
                         if(s.length >= 2 && s[0].equals(assessID) && s[1].equals(u[0])) {
                             status = "YES"; break;
                         }
                     }
                     String mk="-", gr="-", fb="-";
                     for(String[] r : results) {
                         if(r.length > 2 && r[0].equals(u[0]) && r[2].equals(assessID)) {
                             mk=r[3]; gr=r[4]; fb=r[5]; break;
                         }
                     }
                     gradingMasterList.add(new String[]{u[0], u[3], status, mk, gr, fb});
                 }
             }
        }
        updateGradingTable();
    }

    private void updateGradingTable() {
        if(gradingModel == null) return;
        gradingModel.setRowCount(0);
        
        List<String[]> filtered = new ArrayList<>();
        String q = currentGradingSearch.toLowerCase();

        for(String[] row : gradingMasterList) {
            if(q.isEmpty() || row[1].toLowerCase().contains(q) || row[0].toLowerCase().contains(q)) {
                filtered.add(row);
            }
        }

        Comparator<String[]> comp;
        switch(currentGradingSort) {
            case "ID (Asc)": comp = Comparator.comparing((String[] r) -> r[0]); break;
            case "Marks (High-Low)": comp = Comparator.comparing((String[] r) -> { try{return Double.parseDouble(r[3]);}catch(Exception e){return 0.0;} }).reversed(); break;
            default: comp = Comparator.comparing((String[] r) -> r[1]); // Name
        }
        filtered.sort(comp);

        for(String[] r : filtered) gradingModel.addRow(r);
        
        if(gradingStatusLabel != null) gradingStatusLabel.setText("Total Students: " + filtered.size());
    }

    private void refreshFeedbackList() {
        // FIXED: Use centralized path constant
        feedbackMasterList = DataManager.readData(DataManager.COMMENTS_FILE);
    }

    private void updateFeedbackTable() {
        if(feedbackModel == null) return;
        feedbackModel.setRowCount(0);
        
        List<String[]> filtered = new ArrayList<>();
        String q = currentFeedSearch.toLowerCase();
        
        for(String[] c : feedbackMasterList) {
            if(c.length >= 3 && c[0].equals(lecturer.getId())) {
                 if(q.isEmpty() || c[1].toLowerCase().contains(q) || c[2].toLowerCase().contains(q)) {
                     String reply = (c.length > 3) ? c[3] : "-";
                     filtered.add(new String[]{c[1], c[2], reply});
                 }
            }
        }
        
        Comparator<String[]> comp;
        if (currentFeedSort.equals("Student ID (Asc)")) {
            comp = Comparator.comparing((String[] r) -> r[0]);
        } else {
            // Default "Latest" - assuming file order is chronological, we reverse it
            Collections.reverse(filtered);
            comp = null; 
        }
        
        if(comp != null) filtered.sort(comp);
        
        for(String[] row : filtered) feedbackModel.addRow(row);
        
        if(feedbackStatusLabel != null) feedbackStatusLabel.setText("Total Feedback: " + filtered.size());
    }

    private void updateCommentReply(String sid, String comment, String reply) {
        // FIXED: Use centralized path constant
        List<String[]> all = DataManager.readData(DataManager.COMMENTS_FILE);
        List<String> newLines = new ArrayList<>();
        for(String[] c : all) {
             // Criteria: LecturerID, StudentID, Comment Text
            boolean match = (c.length >= 3 && c[0].equals(lecturer.getId()) && c[1].equals(sid) && c[2].equals(comment));
            
            if(!match) {
                newLines.add(String.join(",", c));
            }
        }
        newLines.add(lecturer.getId() + "," + sid + "," + comment + "," + reply);
        // FIXED: Use centralized path constant
        DataManager.overwriteFile(DataManager.COMMENTS_FILE, newLines);
    }

    private void showStudentDetailsDialog(String studentId) {
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        String details = "Student not found.";
        
        for(String[] u : users) {
             if(u.length > 0 && u[0].equals(studentId)) {
                String name = (u.length > 3) ? u[3] : "N/A";
                String email = (u.length > 5) ? u[5] : "N/A";
                String phone = (u.length > 6) ? u[6] : "N/A";
                
                details = "Student ID: " + u[0] + "\n" +
                          "Name: " + name + "\n" +
                          "Email: " + email + "\n" +
                          "Phone: " + phone;
                break;
            }
        }
        JOptionPane.showMessageDialog(this, details, "Student Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteFeedback(String sid, String comment) {
        // FIXED: Use centralized path constant
        List<String[]> all = DataManager.readData(DataManager.COMMENTS_FILE);
        List<String> newLines = new ArrayList<>();
        
        for(String[] c : all) {
            // Criteria: LecturerID, StudentID, Comment Text
            boolean match = (c.length >= 3 && c[0].equals(lecturer.getId()) && c[1].equals(sid) && c[2].equals(comment));
            
            if(!match) {
                newLines.add(String.join(",", c));
            }
        }
        // FIXED: Use centralized path constant
        DataManager.overwriteFile(DataManager.COMMENTS_FILE, newLines);
    }
    
    private void openEditAssessmentDialog(String id) {
        String[] target = null;
        for(String[] a : assessmentList) { if(a[0].equals(id)) { target = a; break; } }
        if(target == null) return;

        JDialog dialog = new JDialog(this, "Edit Assessment " + id, true);
        dialog.setSize(400, 450);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.setBackground(new Color(245, 245, 245));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = new JTextField(target[0]); idField.setEditable(false); idField.setBackground(Color.LIGHT_GRAY);
        JComboBox<String> modBox = new JComboBox<>();
        List<String> mods = lecturer.getAssignedModuleIDs();
        for(String m : mods) modBox.addItem(m);
        modBox.setSelectedItem(target[1]);

        JTextField nameField = new JTextField(target[2]);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Quiz", "Assignment", "Project", "Final Exam"});
        typeBox.setSelectedItem(target[3]);
        JTextField marksField = new JTextField(target[4]);

        int y = 0;
        addDialogRow(content, gbc, y++, "ID (Locked):", idField);
        addDialogRow(content, gbc, y++, "Module:", modBox);
        addDialogRow(content, gbc, y++, "Name:", nameField);
        addDialogRow(content, gbc, y++, "Type:", typeBox);
        addDialogRow(content, gbc, y++, "Max Marks:", marksField);

        JPanel btnPanel = new JPanel();
        JButton saveBtn = createStyledButton("Update", new Color(60, 179, 113));
        JButton cancelBtn = createStyledButton("Cancel", new Color(220, 53, 69));

        saveBtn.addActionListener(e -> {
            try {
                if(Double.parseDouble(marksField.getText()) <= 0) throw new Exception();
            } catch(Exception ex) { showError("Invalid Marks."); return; }

            List<String> newLines = new ArrayList<>();
            for(String[] a : assessmentList) {
                if(a[0].equals(id)) {
                    newLines.add(id + "," + modBox.getSelectedItem() + "," + nameField.getText() + "," + 
                               typeBox.getSelectedItem() + "," + marksField.getText() + "," + a[5]);
                } else {
                    newLines.add(String.join(",", a));
                }
            }
            DataManager.overwriteFile(DataManager.ASSESSMENTS_FILE, newLines);
            refreshAssessmentList();
            updateAssessmentTable();
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "Updated!");
        });
        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(saveBtn); btnPanel.add(cancelBtn);
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addDialogRow(JPanel p, GridBagConstraints gbc, int y, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0.3;
        JLabel l = new JLabel(label); l.setFont(new Font("Arial", Font.BOLD, 12));
        p.add(l, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        comp.setPreferredSize(new Dimension(180, 25));
        p.add(comp, gbc);
    }

    private String generateAssessmentID() {
        refreshAssessmentList();
        int max = 0;
        for(String[] a : assessmentList) {
            if(a.length > 0 && a[0].startsWith("AS")) {
                try {
                    int num = Integer.parseInt(a[0].substring(2));
                    if(num > max) max = num;
                } catch(Exception e){}
            }
        }
        return String.format("AS%03d", max+1);
    }

    private JPanel createSearchAndFilterPanel(JTextField searchField, Runnable onSearch, 
                                            JButton filterBtn, Runnable onFilter, 
                                            JButton sortBtn, Runnable onSort, 
                                            Runnable onClear) {
        JPanel container = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        container.setBackground(new Color(245, 245, 245));
        container.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        if (filterBtn != null) {
            filterBtn.addActionListener(e -> onFilter.run());
            container.add(filterBtn);
        }
        
        if (sortBtn != null) {
            sortBtn.addActionListener(e -> onSort.run());
            container.add(sortBtn);
        }

        container.add(new JLabel("  "));

        searchField.setPreferredSize(new Dimension(200, 30));
        JButton searchBtn = createStyledButton("Search", new Color(225, 190, 231));
        searchBtn.setForeground(new Color(106, 27, 154));
        searchBtn.addActionListener(e -> onSearch.run());

        JButton clearBtn = createStyledButton("Clear", new Color(255, 205, 210));
        clearBtn.setForeground(new Color(198, 40, 40));
        clearBtn.addActionListener(e -> onClear.run());

        container.add(searchField);
        container.add(searchBtn);
        container.add(clearBtn);

        return container;
    }

    private String calculateGrade(double percentage) {
        if(percentage >= 75) return "A+";
        if(percentage >= 70) return "A";
        if(percentage >= 65) return "B+";
        if(percentage >= 60) return "B";
        if(percentage >= 50) return "C";
        return "F";
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    
    private JButton createStyledButton(String t, Color c) {
        JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12)); b.setFocusPainted(false);
        return b;
    }
}