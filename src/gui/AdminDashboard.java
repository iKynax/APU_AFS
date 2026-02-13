package gui;

import core.DataManager;
import model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class AdminDashboard extends JFrame {
    private Administrator admin;
    private JTabbedPane tabbedPane;

    // --- State for User Management Tab ---
    private List<String[]> userMasterList = new ArrayList<>(); // Raw data from file
    private String currentSearchText = "";
    private String currentRoleFilter = "All";
    private String currentSortCriteria = "Role (Default)";
    
    // UI References for User Tab
    private DefaultTableModel userModel;
    private JLabel statusLabel;

    // --- State for Supervision Tab ---
    private List<String[]> supervisionMasterList = new ArrayList<>();
    private String currentSupSearchText = "";
    private String currentSupSortCriteria = "Leader Name (A-Z)";
    private DefaultTableModel supervisionModel;
    private JLabel supervisionStatusLabel;

    // --- State for Class Management Tab ---
    private List<String[]> classMasterList = new ArrayList<>();
    private String currentClassSearchText = "";
    private String currentClassSortCriteria = "Class Code (Asc)";
    private DefaultTableModel classModel;
    private JLabel classStatusLabel;

    // --- State for Grading Tab ---
    private List<String[]> gradingMasterList = new ArrayList<>();
    private DefaultTableModel gradingModel;

    public AdminDashboard(Administrator admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - " + admin.getName());
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        
        JLabel titleLabel = new JLabel(" System Administration", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // NEW: User Info Indicator (Replaces Logout Button)
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userInfoPanel.setOpaque(false);
        userInfoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 10)); // Align text nicely
        
        JLabel userLabel = new JLabel("Logged in as: " + admin.getName() + " (Admin)");
        userLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        userLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userLabel);
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(userInfoPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Pre-load users so lookups work immediately
        refreshUserMasterList();

        // Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        tabbedPane.addTab("Manage Users", createUserManagementPanel());
        tabbedPane.addTab("Supervision", createSupervisionPanel());
        tabbedPane.addTab("Class Management", createClassPanel());
        tabbedPane.addTab("Grading System", createGradingSystemPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    // ==========================================
    // TAB 1: USER MANAGEMENT
    // ==========================================
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Initial Data Load (handled in constructor, but refresh here contextually)
        refreshUserMasterList();

        // 2. Search & Filter Bar
        JTextField searchField = new JTextField(20);
        JButton filterBtn = createStyledButton("Filter: All", new Color(187, 222, 251));
        filterBtn.setForeground(new Color(25, 118, 210)); 
        
        JButton sortBtn = createStyledButton("Sort: Default", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> {
            currentSearchText = searchField.getText().trim();
            updateUserTableDisplay();
        };

        Runnable onFilter = () -> {
            String[] roles = {"All", "Administrator", "AcademicLeader", "Lecturer", "Student"};
            String choice = (String) JOptionPane.showInputDialog(this, "Select Role to User:", "Filter Users",
                    JOptionPane.QUESTION_MESSAGE, null, roles, currentRoleFilter);
            if (choice != null) {
                currentRoleFilter = choice;
                filterBtn.setText("Filter: " + choice);
                updateUserTableDisplay();
            }
        };

        Runnable onSort = () -> {
            String[] criteria = {"Role (Default)", "Username A-Z", "Username Z-A", "ID Ascending"};
            String choice = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort Users",
                    JOptionPane.QUESTION_MESSAGE, null, criteria, currentSortCriteria);
            if(choice != null) {
                currentSortCriteria = choice;
                sortBtn.setText("Sort: " + choice);
                updateUserTableDisplay();
            }
        };
        
        Runnable onClear = () -> {
            searchField.setText("");
            currentSearchText = "";
            currentRoleFilter = "All";
            currentSortCriteria = "Role (Default)";
            filterBtn.setText("Filter: All");
            sortBtn.setText("Sort: Default");
            updateUserTableDisplay();
        };

        JPanel toolbar = createSearchAndFilterPanel(searchField, onSearch, filterBtn, onFilter, sortBtn, onSort, onClear);
        panel.add(toolbar, BorderLayout.NORTH);

        // 3. Table
        String[] columns = {"ID", "Username", "Name", "Role", "Email", "Phone", "Status"};
        userModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(userModel);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.setAutoCreateRowSorter(false); 
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 4. Bottom Actions
        JPanel bottomPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Total Users: " + userMasterList.size());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addBtn = createStyledButton("Register New User", new Color(60, 179, 113));
        JButton editBtn = createStyledButton("Update Selected", new Color(70, 130, 180));
        JButton deleteBtn = createStyledButton("Delete Selected", new Color(220, 53, 69));
        
        addBtn.addActionListener(e -> openUserDialog(null));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String id = (String) userModel.getValueAt(row, 0);
                openUserDialog(id);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });
        deleteBtn.addActionListener(e -> deleteSelectedUser(table));

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        
        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(btnPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        updateUserTableDisplay(); 
        return panel;
    }

    private void refreshUserMasterList() {
        userMasterList = DataManager.readData(DataManager.USERS_FILE);
    }

    private void updateUserTableDisplay() {
        if (userMasterList == null) return;
        List<String[]> filtered = new ArrayList<>(userMasterList);

        if (!currentSearchText.isEmpty()) {
            String q = currentSearchText.toLowerCase();
            filtered = filtered.stream()
                .filter(u -> u.length >= 7 && (
                    u[0].toLowerCase().contains(q) || u[1].toLowerCase().contains(q) || 
                    u[3].toLowerCase().contains(q) || u[5].toLowerCase().contains(q)))
                .collect(Collectors.toList());
        }

        if (!currentRoleFilter.equals("All")) {
            filtered = filtered.stream()
                .filter(u -> u.length >= 9 && u[8].equalsIgnoreCase(currentRoleFilter))
                .collect(Collectors.toList());
        }

        Comparator<String[]> comparator;
        switch (currentSortCriteria) {
            case "Username A-Z": comparator = Comparator.comparing(u -> u[1].toLowerCase()); break;
            case "Username Z-A": comparator = Comparator.comparing((String[] u) -> u[1].toLowerCase()).reversed(); break;
            case "ID Ascending": comparator = Comparator.comparing(u -> u[0]); break;
            default: comparator = Comparator.comparing((String[] u) -> u[8]).thenComparing(u -> u[0]);
        }
        filtered.sort(comparator);

        userModel.setRowCount(0);
        for (String[] u : filtered) {
            if (u.length >= 9 && !u[0].trim().isEmpty()) {
                userModel.addRow(new Object[]{u[0], u[1], u[3], u[8], u[5], u[6], "Active"});
            }
        }
        
        if (statusLabel != null) {
            String text = "Showing " + filtered.size() + " of " + userMasterList.size() + " users";
            if (!currentRoleFilter.equals("All")) text += " (Role: " + currentRoleFilter + ")";
            if (!currentSearchText.isEmpty()) text += " (Search: '" + currentSearchText + "')" ;
            statusLabel.setText(text);
        }
    }

    // ==========================================
    // TAB 2: SUPERVISION (Re-ordered)
    // ==========================================
    private JPanel createSupervisionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Data Load
        refreshSupervisionMasterList();

        // 2. Top Container (Action Panel + Toolbar)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // A. Assignment/Action Panel (Moved to Top)
        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setBorder(BorderFactory.createTitledBorder("Manage Assignments"));
        
        JPanel assignForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        JComboBox<String> leaderBox = new JComboBox<>();
        JComboBox<String> lecturerBox = new JComboBox<>();
        loadRolesIntoBox(leaderBox, "AcademicLeader");
        loadRolesIntoBox(lecturerBox, "Lecturer");

        JButton refreshListsBtn = createStyledButton("Refresh Lists", new Color(176, 196, 222));
        refreshListsBtn.setForeground(Color.DARK_GRAY);
        JButton assignBtn = createStyledButton("Confirm Assignment", new Color(60, 179, 113));
        JButton deleteSupBtn = createStyledButton("Remove Selected", new Color(220, 53, 69));

        assignForm.add(new JLabel("Leader:")); assignForm.add(leaderBox);
        assignForm.add(new JLabel("Lecturer:")); assignForm.add(lecturerBox);
        assignForm.add(refreshListsBtn);
        assignForm.add(assignBtn);
        assignForm.add(new JSeparator(SwingConstants.VERTICAL));
        assignForm.add(deleteSupBtn);

        actionPanel.add(assignForm, BorderLayout.CENTER);
        topContainer.add(actionPanel);
        topContainer.add(Box.createVerticalStrut(10)); // Spacer

        // B. Search/Sort Toolbar
        JTextField searchField = new JTextField(20);
        JButton sortBtn = createStyledButton("Sort: Name (A-Z)", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> {
            currentSupSearchText = searchField.getText().trim();
            updateSupervisionTableDisplay();
        };

        Runnable onSort = () -> {
            String[] criteria = {"Leader Name (A-Z)", "Lecturer Name (A-Z)"};
            String choice = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort Supervision",
                    JOptionPane.QUESTION_MESSAGE, null, criteria, currentSupSortCriteria);
            if (choice != null) {
                currentSupSortCriteria = choice;
                sortBtn.setText("Sort: " + choice);
                updateSupervisionTableDisplay();
            }
        };

        Runnable onClear = () -> {
            searchField.setText("");
            currentSupSearchText = "";
            currentSupSortCriteria = "Leader Name (A-Z)";
            sortBtn.setText("Sort: Leader Name (A-Z)");
            updateSupervisionTableDisplay();
        };

        JPanel toolbar = createSearchAndFilterPanel(searchField, onSearch, null, null, sortBtn, onSort, onClear);
        topContainer.add(toolbar);

        panel.add(topContainer, BorderLayout.NORTH);

        // 3. Table
        supervisionModel = new DefaultTableModel(new String[]{"Academic Leader (Manager)", "Lecturer (Subordinate)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(supervisionModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setAutoCreateRowSorter(false);
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        // 4. Status Bar
        supervisionStatusLabel = new JLabel("Total Assignments: 0");
        supervisionStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(supervisionStatusLabel, BorderLayout.SOUTH);

        // --- Logic Implementation ---
        refreshListsBtn.addActionListener(e -> {
            refreshUserMasterList(); 
            loadRolesIntoBox(leaderBox, "AcademicLeader");
            loadRolesIntoBox(lecturerBox, "Lecturer");
            JOptionPane.showMessageDialog(this, "Dropdown lists refreshed.");
        });

        assignBtn.addActionListener(e -> {
            if (leaderBox.getSelectedItem() == null || lecturerBox.getSelectedItem() == null) return;
            
            String leaderSelection = (String) leaderBox.getSelectedItem();
            String lecturerSelection = (String) lecturerBox.getSelectedItem();
            String leaderId = leaderSelection.split(":")[0];
            String lecturerId = lecturerSelection.split(":")[0];

            for (String[] sup : supervisionMasterList) {
                if (sup.length >= 2 && sup[1].equals(lecturerId)) {
                    showError("Lecturer " + lecturerId + " is already assigned to a supervisor (" + sup[0] + ").\nPlease remove the existing assignment first.");
                    return;
                }
            }
            
            String line = leaderId + "," + lecturerId;
            DataManager.appendData(DataManager.SUPERVISION_FILE, line);
            refreshSupervisionMasterList();
            updateSupervisionTableDisplay();
            JOptionPane.showMessageDialog(this, "Assigned Successfully!");
        });

        deleteSupBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select an assignment row to remove.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String leaderCell = (String) supervisionModel.getValueAt(row, 0);
            String lectCell = (String) supervisionModel.getValueAt(row, 1);
            String leaderId = extractIdFromCell(leaderCell);
            String lecturerId = extractIdFromCell(lectCell);

            int confirm = JOptionPane.showConfirmDialog(this, 
                "Remove supervision?\nLeader: " + leaderCell + "\nLecturer: " + lectCell, 
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                 List<String> keep = new ArrayList<>();
                List<String[]> currentData = DataManager.readData(DataManager.SUPERVISION_FILE);
                for(String[] s : currentData) {
                    if (s.length >= 2 && !(s[0].equals(leaderId) && s[1].equals(lecturerId))) {
                        keep.add(String.join(",", s));
                    }
                }
                DataManager.overwriteFile(DataManager.SUPERVISION_FILE, keep);
                refreshSupervisionMasterList();
                updateSupervisionTableDisplay();
            }
        });

        updateSupervisionTableDisplay();
        return panel;
    }

    private String extractIdFromCell(String cellValue) {
        // Expect format "Name (ID)"
        int lastOpen = cellValue.lastIndexOf('(');
        int lastClose = cellValue.lastIndexOf(')');
        if (lastOpen != -1 && lastClose != -1 && lastClose > lastOpen) {
            return cellValue.substring(lastOpen + 1, lastClose);
        }
        return cellValue; // Fallback
    }

    private void updateSupervisionTableDisplay() {
        if (supervisionMasterList == null) return;
        List<String[]> filtered = new ArrayList<>();

        // Resolve names first
        List<String[]> resolvedList = new ArrayList<>();
        for (String[] row : supervisionMasterList) {
            if (row.length < 2) continue;
            // Get raw name "Name (ID)", then split to get just Name for searching if needed
            String leaderFull = getNameById(row[0]);
            String lectFull = getNameById(row[1]);
            
            // Format for filter check: ID, Name
            String leaderNameOnly = leaderFull.split("\\(")[0].trim();
            String lectNameOnly = lectFull.split("\\(")[0].trim();

            resolvedList.add(new String[]{row[0], row[1], leaderFull, lectFull, leaderNameOnly, lectNameOnly});
        }

        String q = currentSupSearchText.toLowerCase();
        for (String[] row : resolvedList) {
            if (q.isEmpty() || row[4].toLowerCase().contains(q) || row[5].toLowerCase().contains(q)) {
                filtered.add(row);
            }
        }

        Comparator<String[]> comparator;
        switch (currentSupSortCriteria) {
            case "Lecturer Name (A-Z)": comparator = Comparator.comparing(r -> r[5]); break;
            default: comparator = Comparator.comparing(r -> r[4]); // Leader Name
        }
        filtered.sort(comparator);

        supervisionModel.setRowCount(0);
        for (String[] row : filtered) {
             // Columns: Leader Full, Lecturer Full
            supervisionModel.addRow(new Object[]{row[2], row[3]});
        }
        
        if (supervisionStatusLabel != null) {
            supervisionStatusLabel.setText("Total Assignments: " + filtered.size());
        }
    }

    // ==========================================
    // TAB 3: CLASS MANAGEMENT (Enhanced)
    // ==========================================
    private JPanel createClassPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Data Load
        refreshClassMasterList();

        // 2. Top Container (Manage Panel + Toolbar)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // A. Manage Classes Panel (Moved to Top)
        JPanel managePanel = new JPanel(new BorderLayout());
        managePanel.setBorder(BorderFactory.createTitledBorder("Manage Classes"));

        JPanel createForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        JTextField classCodeField = new JTextField(10);
        JComboBox<String> moduleBox = new JComboBox<>();
        loadModulesIntoBox(moduleBox);
        
        JButton createBtn = createStyledButton("Create Class", new Color(100, 149, 237));
        JButton deleteBtn = createStyledButton("Delete Selected", new Color(220, 53, 69));

        createForm.add(new JLabel("Class Code (Start with 'CL'):")); createForm.add(classCodeField);
        createForm.add(new JLabel("Select Module:")); createForm.add(moduleBox);
        createForm.add(createBtn);
        createForm.add(new JSeparator(SwingConstants.VERTICAL));
        createForm.add(deleteBtn);

        managePanel.add(createForm, BorderLayout.CENTER);
        topContainer.add(managePanel);
        topContainer.add(Box.createVerticalStrut(10));

        // B. Toolbar
        JTextField searchField = new JTextField(20);
        JButton sortBtn = createStyledButton("Sort: Default", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> {
            currentClassSearchText = searchField.getText().trim();
            updateClassTableDisplay();
        };

        Runnable onSort = () -> {
            String[] criteria = {"Class Code (Asc)", "Module Code (Asc)"};
            String choice = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort Classes",
                    JOptionPane.QUESTION_MESSAGE, null, criteria, currentClassSortCriteria);
            if(choice != null) {
                currentClassSortCriteria = choice;
                sortBtn.setText("Sort: " + choice);
                updateClassTableDisplay();
            }
        };

        Runnable onClear = () -> {
            searchField.setText("");
            currentClassSearchText = "";
            currentClassSortCriteria = "Class Code (Asc)";
            sortBtn.setText("Sort: Default");
            updateClassTableDisplay();
        };

        JPanel toolbar = createSearchAndFilterPanel(searchField, onSearch, null, null, sortBtn, onSort, onClear);
        topContainer.add(toolbar);

        panel.add(topContainer, BorderLayout.NORTH);

        // 3. Table
        classModel = new DefaultTableModel(new String[]{"Class Code", "Linked Module Code", "Module Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable classTable = new JTable(classModel);
        classTable.setRowHeight(30);
        classTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        classTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        classTable.setAutoCreateRowSorter(false);
        classTable.setShowGrid(true);
        classTable.setGridColor(Color.LIGHT_GRAY);
        
        panel.add(new JScrollPane(classTable), BorderLayout.CENTER);

        // 4. Status Bar
        classStatusLabel = new JLabel("Total Classes: 0");
        classStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(classStatusLabel, BorderLayout.SOUTH);

        // --- Event Listeners ---
        createBtn.addActionListener(e -> {
            String code = classCodeField.getText().trim();
            
            if(code.isEmpty() || moduleBox.getSelectedItem() == null) {
                showError("Please enter a Class Code and select a Module.");
                return;
            }

            // Validation 1: Prefix Check (Updated message)
            if(!code.startsWith("CL")) {
                showError("Class Code must start with 'CL' (e.g., CL001)."); 
                return;
            }

            String modSelection = (String) moduleBox.getSelectedItem();
            String modCode = modSelection.split(":")[0];

            for(String[] cls : classMasterList) {
                if(cls.length >= 2 && cls[1].equals(modCode)) {
                    showError("Module " + modCode + " is already linked to Class " + cls[0] + ".\nA module can only have one class.");
                    return;
                }
                if(cls.length >= 1 && cls[0].equals(code)) {
                     showError("Class Code " + code + " already exists.");
                     return;
                }
            }

            DataManager.appendData(DataManager.CLASSES_FILE, code + "," + modCode);
            JOptionPane.showMessageDialog(this, "Class Created Successfully!");
            classCodeField.setText("");
            
            refreshClassMasterList();
            updateClassTableDisplay();
        });

        // Delete Logic
        deleteBtn.addActionListener(e -> {
            int row = classTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a class to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String classCode = (String) classModel.getValueAt(row, 0);
            String modCode = (String) classModel.getValueAt(row, 1);

            int confirm = JOptionPane.showConfirmDialog(this, 
                "Delete Class " + classCode + " linked to " + modCode + "?", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                List<String> keep = new ArrayList<>();
                List<String[]> currentData = DataManager.readData(DataManager.CLASSES_FILE);
                for(String[] c : currentData) {
                    // Match based on unique class code
                    if (c.length >= 1 && !c[0].equals(classCode)) {
                        keep.add(String.join(",", c));
                    }
                }
                DataManager.overwriteFile(DataManager.CLASSES_FILE, keep);
                refreshClassMasterList();
                updateClassTableDisplay();
            }
        });

        updateClassTableDisplay();

        return panel;
    }

    // ==========================================
    // TAB 4: GRADING SYSTEM (Enhanced)
    // ==========================================
    private JPanel createGradingSystemPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Data Load
        refreshGradingMasterList();

        // 2. Top Container (Manage Panel)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        JPanel managePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        managePanel.setBorder(BorderFactory.createTitledBorder("Manage Grading Scale"));
        
        JTextField gradeField = new JTextField(5);
        JTextField minField = new JTextField(5);
        JTextField maxField = new JTextField(5);
        
        JButton addBtn = createStyledButton("Add Grade", new Color(60, 179, 113));
        JButton deleteBtn = createStyledButton("Delete Selected", new Color(220, 53, 69));

        managePanel.add(new JLabel("Grade Name:")); managePanel.add(gradeField);
        managePanel.add(new JLabel("Min Marks:")); managePanel.add(minField);
        managePanel.add(new JLabel("Max Marks:")); managePanel.add(maxField);
        managePanel.add(new JSeparator(SwingConstants.VERTICAL));
        managePanel.add(addBtn);
        managePanel.add(deleteBtn);

        topContainer.add(managePanel);
        panel.add(topContainer, BorderLayout.NORTH);

        // 3. Table (2 Columns Only)
        gradingModel = new DefaultTableModel(new String[]{"Grade Letter", "Mark Range"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(gradingModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setAutoCreateRowSorter(false); // We handle sorting manually
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
        
        // Center alignment for columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // 4. Status Bar (optional visual anchor)
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel hintLabel = new JLabel("System auto-sorts grades from highest to lowest.");
        hintLabel.setForeground(Color.GRAY);
        statusPanel.add(hintLabel);
        panel.add(statusPanel, BorderLayout.SOUTH);

        // --- Logic: Add Grade ---
        addBtn.addActionListener(e -> {
            String grade = gradeField.getText().trim();
            String minStr = minField.getText().trim();
            String maxStr = maxField.getText().trim();

            if(grade.isEmpty() || minStr.isEmpty() || maxStr.isEmpty()) {
                showError("All fields are required."); return;
            }

            // A. Numeric Validation
            double min, max;
            try {
                min = Double.parseDouble(minStr);
                max = Double.parseDouble(maxStr);
            } catch (NumberFormatException ex) {
                showError("Min and Max must be valid numbers."); return;
            }

            // B. Logic Validation
            if (min < 0 || max < 0) { showError("Marks cannot be negative."); return; }
            if (min > max) { showError("Min marks cannot be greater than Max marks."); return; }

            // C. Overlap & Duplicate Check
            for(String[] row : gradingMasterList) {
                if(row.length < 3) continue;
                String exName = row[0];
                double exMin = Double.parseDouble(row[1]);
                double exMax = Double.parseDouble(row[2]);

                // Check Name
                if(exName.equalsIgnoreCase(grade)) {
                    showError("Grade '" + grade + "' already exists."); return;
                }

                // Check Range Overlap: (StartA <= EndB) and (EndA >= StartB)
                if (Math.max(min, exMin) <= Math.min(max, exMax)) {
                    showError("Range [" + min + "-" + max + "] overlaps with existing grade " + 
                              exName + " [" + exMin + "-" + exMax + "].");
                    return;
                }
            }

            // Success: Add & Save
            // Note: Standardize format (e.g. integer if whole numbers, else string)
            gradingMasterList.add(new String[]{grade, minStr, maxStr});
            saveGradingListToFile();
            
            updateGradingTableDisplay();
            gradeField.setText(""); minField.setText(""); maxField.setText("");
            JOptionPane.showMessageDialog(this, "Grade Added Successfully!");
        });

        // --- Logic: Delete Grade ---
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a grade to delete.");
                return;
            }

            String gradeToDelete = (String) gradingModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete grade " + gradeToDelete + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            
            if(confirm == JOptionPane.YES_OPTION) {
                gradingMasterList.removeIf(item -> item[0].equals(gradeToDelete));
                saveGradingListToFile();
                updateGradingTableDisplay();
            }
        });

        // Initial Table Paint
        updateGradingTableDisplay();
        return panel;
    }

    private void refreshGradingMasterList() {
        gradingMasterList = new ArrayList<>(DataManager.readData(DataManager.GRADING_SCALE_FILE));
    }

    private void saveGradingListToFile() {
        List<String> lines = new ArrayList<>();
        // Sort before saving to keep file tidy? Optional.
        for(String[] row : gradingMasterList) {
            lines.add(String.join(",", row));
        }
        DataManager.overwriteFile(DataManager.GRADING_SCALE_FILE, lines);
    }

    private void updateGradingTableDisplay() {
        if(gradingMasterList == null) return;

        // 1. Sort: Highest Min Marks first (Descending)
        gradingMasterList.sort((a, b) -> {
            try {
                double minA = Double.parseDouble(a[1]);
                double minB = Double.parseDouble(b[1]);
                return Double.compare(minB, minA); // Descending
            } catch(Exception e) { return 0; }
        });

        // 2. Display
        gradingModel.setRowCount(0);
        for(String[] row : gradingMasterList) {
            if(row.length >= 3) {
                String range = row[1] + " - " + row[2];
                gradingModel.addRow(new Object[]{row[0], range});
            }
        }
    }
    
    // ==========================================
    // TAB 5: PROFILE (Modern UI)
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
        headerBanner.setBackground(new Color(70, 130, 180)); // Steel Blue
        headerBanner.setPreferredSize(new Dimension(500, 130)); // Slightly taller for centering
        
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
                g2.setColor(new Color(70, 130, 180));
                g2.fillOval(15, 15, 90, 90);
                
                // Initials
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 40));
                String initials = admin.getName().length() > 0 ? admin.getName().substring(0, 1).toUpperCase() : "A";
                FontMetrics fm = g2.getFontMetrics();
                int x = (120 - fm.stringWidth(initials)) / 2;
                int y = ((120 - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(initials, x, y);
            }
        };
        avatarPanel.setPreferredSize(new Dimension(120, 120));
        avatarPanel.setOpaque(false);
        
        // Wrapper for Centering Avatar using GridBagLayout (Centers horizontally and vertically)
        JPanel avatarWrapper = new JPanel(new GridBagLayout());
        avatarWrapper.setBackground(new Color(70, 130, 180));
        avatarWrapper.add(avatarPanel);
        
        headerBanner.add(avatarWrapper, BorderLayout.CENTER);
        cardObj.add(headerBanner);

        // 5. User Details
        JPanel detailsPanel = new JPanel(new GridLayout(6, 1, 10, 15));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        addModernInfoRow(detailsPanel, "FULL NAME", admin.getName());
        addModernInfoRow(detailsPanel, "ROLE", "System Administrator");
        addModernInfoRow(detailsPanel, "USER ID", admin.getId());
        addModernInfoRow(detailsPanel, "EMAIL ADDRESS", admin.getEmail());
        addModernInfoRow(detailsPanel, "PHONE NUMBER", admin.getPhone());
        
        cardObj.add(detailsPanel);
        
        // 6. Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton editProfileBtn = createStyledButton("Edit My Profile", new Color(70, 130, 180));
        editProfileBtn.setPreferredSize(new Dimension(180, 40));
        editProfileBtn.addActionListener(e -> {
            openUserDialog(admin.getId());
        });

        // NEW: Red Logout Button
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

    /**
     * Unified Dialog for both Creating and Editing Users with Validation
     */
    private void openUserDialog(String targetId) {
        boolean isEditMode = (targetId != null);
        String title = isEditMode ? "Update User Details" : "Register New User";
        
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(500, 650);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Components
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Administrator", "AcademicLeader", "Lecturer", "Student"});
        JTextField idField = new JTextField(); idField.setEditable(false);
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField nameField = new JTextField();
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female"});
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField ageField = new JTextField();

        // If Edit Mode, pre-fill data using helper
        String[] existingData = isEditMode ? findUserById(targetId) : null;
        if (isEditMode && existingData != null) {
            idField.setText(existingData[0]);
            userField.setText(existingData[1]);
            passField.setText(existingData[2]);
            nameField.setText(existingData[3]);
            genderBox.setSelectedItem(existingData[4]);
            emailField.setText(existingData[5]);
            phoneField.setText(existingData[6]);
            ageField.setText(existingData[7]);
            roleBox.setSelectedItem(existingData[8]);
            
            roleBox.setEnabled(false); // Lock role during edit
        } else {
            // New Mode: Trigger ID generation on role change
            roleBox.addActionListener(e -> {
                String selectedRole = (String) roleBox.getSelectedItem();
                idField.setText(generateNextId(selectedRole));
            });
            idField.setText(generateNextId((String)roleBox.getSelectedItem())); 
        }

        // Layout Adding
        int row = 0;
        addFormRow(formPanel, gbc, row++, "Select Role:", roleBox);
        addFormRow(formPanel, gbc, row++, "User ID (Auto):", idField);
        addFormRow(formPanel, gbc, row++, "Username:", userField);
        addFormRow(formPanel, gbc, row++, "Password:", passField);
        addFormRow(formPanel, gbc, row++, "Full Name:", nameField);
        addFormRow(formPanel, gbc, row++, "Gender:", genderBox);
        addFormRow(formPanel, gbc, row++, "Email:", emailField);
        addFormRow(formPanel, gbc, row++, "Phone:", phoneField);
        addFormRow(formPanel, gbc, row++, "Age:", ageField);

        // Buttons
        JPanel btnPanel = new JPanel();
        JButton saveBtn = createStyledButton(isEditMode ? "Update" : "Register", new Color(60, 179, 113));
        JButton cancelBtn = createStyledButton("Cancel", new Color(220, 53, 69));

        saveBtn.addActionListener(e -> {
            if (validateAndSaveUser(isEditMode, idField.getText(), userField.getText(), new String(passField.getPassword()),
                    nameField.getText(), (String)genderBox.getSelectedItem(), emailField.getText(),
                    phoneField.getText(), ageField.getText(), (String)roleBox.getSelectedItem())) {
                
                // IMPORTANT: Refresh master list from file after save, then update filters
                refreshUserMasterList(); 
                updateUserTableDisplay();
                dialog.dispose();
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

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

    private boolean validateAndSaveUser(boolean isEditMode, String id, String user, String pass, String name, String gender, String email, String phone, String ageStr, String role) {
        if (user.isEmpty() || pass.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty() || ageStr.isEmpty()) {
            showError("All fields must be filled.");
            return false;
        }

        if (!pass.matches("^(?=.*[0-9])(?=.*[a-zA-Z])[^,]{6,}$")) {
            showError("Password must contain at least 6 characters, include both letters and numbers, and no commas.");
            return false;
        }

        if (!name.matches("^[a-zA-Z .'-]+$")) {
            showError("Name contains invalid characters (Allowed: Letters, spaces, '.', '-', ''').");
            return false;
        }

        try {
            int age = Integer.parseInt(ageStr);
            if (age < 16 || age > 100) { showError("Age must be between 16 and 100"); return false; }
        } catch (NumberFormatException e) {
            showError("Age must be a valid number."); return false;
        }

        if (!phone.matches("\\d{10,11}")) { 
            showError("Phone must be 10-11 digits without hyphens."); return false;
        }

        if (!Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matcher(email).matches()) {
            showError("Invalid Email Format."); return false;
        }

        List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
        List<String> newLines = new ArrayList<>();
        String extraData = "NONE"; 

        // Uniqueness check for username, email, and phone (applies to both create and edit)
        for (String[] u : allUsers) {
            if (u.length < 7) continue;
            // Skip the current user being edited so they can keep their own values
            if (isEditMode && u[0].equals(id)) continue;

            if (u[1].equalsIgnoreCase(user)) {
                showError("Username '" + user + "' is already taken.");
                return false;
            }
            if (u[5].equalsIgnoreCase(email)) {
                showError("Email '" + email + "' is already in use.");
                return false;
            }
            if (u[6].equals(phone)) {
                showError("Phone number '" + phone + "' is already associated with another account.");
                return false;
            }
        }

        if (isEditMode) {
            for (String[] u : allUsers) {
                if (u[0].equals(id)) {
                    if (u.length > 9) extraData = u[9]; 
                    break;
                }
            }
            for (String[] u : allUsers) {
                if (!u[0].equals(id)) newLines.add(String.join(",", u));
            }
        } else {
            newLines.addAll(convertToStringList(allUsers));
        }

        String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                id, user, pass, name, gender, email, phone, ageStr, role, extraData);
        newLines.add(line);

        DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
        JOptionPane.showMessageDialog(this, isEditMode ? "User Updated Successfully" : "User Registered Successfully");
        return true;
    }

    private String generateNextId(String role) {
        String prefix;
        switch (role) {
            case "Administrator": prefix = "A"; break;
            case "AcademicLeader": prefix = "AL"; break;
            case "Lecturer": prefix = "L"; break;
            case "Student": prefix = "S"; break;
            default: prefix = "U";
        }

        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        int maxId = 0;
        for (String[] u : users) {
            if (u.length > 0 && u[0].startsWith(prefix)) {
                try {
                    String numPart = u[0].substring(prefix.length());
                    int num = Integer.parseInt(numPart);
                    if (num > maxId) maxId = num;
                } catch (NumberFormatException e) { /* ignore */ }
            }
        }
        return String.format("%s%03d", prefix, maxId + 1);
    }
    
    private String[] findUserById(String id) {
        for(String[] u : userMasterList) if(u[0].equals(id)) return u;
        return null;
    }

    private List<String> convertToStringList(List<String[]> list) {
        List<String> res = new ArrayList<>();
        for(String[] arr : list) res.add(String.join(",", arr));
        return res;
    }

    private void deleteSelectedUser(JTable table) {
        int row = table.getSelectedRow();
        if(row != -1) {
            String uid = (String) userModel.getValueAt(row, 0);
            
            if(uid.equals(admin.getId())) {
                showError("You cannot delete your own account while logged in.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Delete user " + uid + "? This Action cannot be undone.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                List<String[]> all = DataManager.readData(DataManager.USERS_FILE);
                List<String> keep = new ArrayList<>();
                for(String[] u : all) if(!u[0].equals(uid)) keep.add(String.join(",", u));
                DataManager.overwriteFile(DataManager.USERS_FILE, keep);
                
                refreshUserMasterList();
                updateUserTableDisplay();
            }
        } else {
           showError("Please select a user to delete.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE); 
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    // ==========================================
    // MISSING HELPER METHODS RECOVERY
    // ==========================================

    private void refreshSupervisionMasterList() {
        supervisionMasterList = DataManager.readData(DataManager.SUPERVISION_FILE);
    }

    private void loadRolesIntoBox(JComboBox<String> box, String role) {
        box.removeAllItems();
        // Uses the cached list from userMasterList
        if (userMasterList == null || userMasterList.isEmpty()) {
            refreshUserMasterList();
        }
        for(String[] u : userMasterList) {
             if(u.length >= 9 && u[8].equals(role)) {
                box.addItem(u[0] + ": " + u[3]);
            }
        }
    }

    private String getNameById(String id) {
        // Optimized look up from local memory
        if (userMasterList == null) refreshUserMasterList();
        
        for(String[] u : userMasterList) {
            if(u[0].equals(id)) return u[3] + " (" + u[0] + ")";
        }
        return id;
    }

    /**
     * REUSABLE Helper: Handles null buttons/actions gracefully
     * Used by both User Management and Supervision tabs
     */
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

        container.add(new JLabel("  ")); // Spacer

        // Search Section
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

    private void loadModulesIntoBox(JComboBox<String> box) {
        box.removeAllItems();
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);
        for(String[] m : modules) {
            if(m.length >= 2) {
                // Format: Code: Name
                box.addItem(m[0] + ": " + m[1]);
            }
        }
    }

    // ==========================================
    // MISSING CLASS MANAGEMENT HELPERS
    // ==========================================

    private void refreshClassMasterList() {
        classMasterList = DataManager.readData(DataManager.CLASSES_FILE);
    }

    private void updateClassTableDisplay() {
        if (classMasterList == null) return;
        List<String[]> filtered = new ArrayList<>();
        
        // Helper to get module name for display/search logic
        List<String[]> allModules = DataManager.readData(DataManager.MODULES_FILE);
        
        for (String[] cls : classMasterList) {
            if (cls.length < 2) continue;
            String modName = "Unknown";
            // Find module name matching the code
            for(String[] m : allModules) {
                 if(m.length >= 2 && m[0].equals(cls[1])) {
                     modName = m[1]; break;
                 }
            }
            // Store: 0:ClassCode, 1:ModCode, 2:ModName
            filtered.add(new String[]{cls[0], cls[1], modName});
        }

        // Search Logic
        String q = currentClassSearchText.toLowerCase();
        if (!q.isEmpty()) {
            filtered = filtered.stream()
                .filter(c -> c[0].toLowerCase().contains(q) || c[1].toLowerCase().contains(q) || c[2].toLowerCase().contains(q))
                .collect(Collectors.toList());
        }

        // Sort Logic
        Comparator<String[]> comparator;
        switch (currentClassSortCriteria) {
            case "Module Code (Asc)": comparator = Comparator.comparing(c -> c[1]); break;
            default: comparator = Comparator.comparing(c -> c[0]); // Class Code
        }
        filtered.sort(comparator);

        // Update Table
        classModel.setRowCount(0);
        for(String[] row : filtered) {
             classModel.addRow(row);
        }
        
        // Update Status Label
        if (classStatusLabel != null) {
            classStatusLabel.setText("Total Classes: " + filtered.size());
        }
    }
}