package gui;

import core.DataManager;
import model.*;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class StudentDashboard extends JFrame {
    private Student student;
    private JTabbedPane tabbedPane;
    
    // UPDATED: Used centralized constants to ensure path resolution works
    private static final String COMMENTS_FILE = DataManager.COMMENTS_FILE;
    private static final String SUBMISSIONS_FILE = DataManager.SUBMISSIONS_FILE;

    // Theme Color
    private static final Color THEME_COLOR = new Color(255, 140, 0); // Dark Orange

    // State Variables for Registration Tab
    private String currentClassSearch = "";
    private String currentClassSort = "Class Code (Asc)";
    private String currentClassFilter = "All Statuses";
    private DefaultTableModel classModel;
    
    // State Variables for Submission & Results Tabs
    private String currentSubmitSearch = "";
    private String currentResultSearch = "";

    // State for Submission Panel
    private JPanel dynamicSubmissionContent;

    public StudentDashboard(Student student) {
        this.student = student;
        setTitle("Student Dashboard - " + student.getName());
        setSize(1200, 800); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. Header (Orange Theme)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(THEME_COLOR);

        JLabel titleLabel = new JLabel(" Student Portal", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userInfoPanel.setOpaque(false);
        userInfoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 10));
        
        JLabel userLabel = new JLabel("Logged in as: " + student.getName() + " (Student)");
        userLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        userLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userLabel);
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(userInfoPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        
        tabbedPane.addTab("Register for Classes", createRegistrationPanel());
        tabbedPane.addTab("Submit Assessments", createSubmitPanel());
        tabbedPane.addTab("My Results", createResultsPanel());
        tabbedPane.addTab("Feedback to Lecturer", createFeedbackPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
        
        // Ensure submission file exists (using DataManager logic essentially)
        
        setVisible(true);
    }

    // ==========================================
    // TAB 1: CLASS REGISTRATION
    // ==========================================
    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Data Model
        classModel = new DefaultTableModel(new String[]{"Class Code", "Module Name", "Status", "ModCode_Hidden"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        // 2. Top Container (Actions + Search)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // A. Management Block
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Manage Enrollment"));
        actionPanel.setBackground(new Color(250, 250, 250)); // Light BG

        JButton registerBtn = createStyledButton("Register Selected", new Color(60, 179, 113)); // Green
        JButton unenrollBtn = createStyledButton("Unenroll Selected", new Color(220, 53, 69)); // Red
        JButton refreshBtn = createStyledButton("Refresh List", new Color(100, 149, 237));     // Blue

        actionPanel.add(registerBtn);
        actionPanel.add(unenrollBtn);
        actionPanel.add(new JSeparator(SwingConstants.VERTICAL));
        actionPanel.add(refreshBtn);

        topContainer.add(actionPanel);
        topContainer.add(Box.createVerticalStrut(10));

        // B. Generic Toolbar (Search, Filter, Sort)
        JTextField searchField = new JTextField(20);
        JButton filterBtn = createStyledButton("Filter: All Statuses", new Color(187, 222, 251));
        filterBtn.setForeground(new Color(25, 118, 210));
        JButton sortBtn = createStyledButton("Sort: Class Code (Asc)", new Color(255, 249, 196));
        sortBtn.setForeground(new Color(245, 127, 23));

        Runnable onSearch = () -> { currentClassSearch = searchField.getText().trim(); loadClasses(classModel); };
        
        Runnable onFilter = () -> {
            String[] opts = {"All Statuses", "Enrolled", "Available"};
            String c = (String) JOptionPane.showInputDialog(this, "Filter Status:", "Filter", JOptionPane.QUESTION_MESSAGE, null, opts, currentClassFilter);
            if(c != null) { currentClassFilter = c; filterBtn.setText("Filter: " + c); loadClasses(classModel); }
        };

        Runnable onSort = () -> {
            String[] opts = {"Class Code (Asc)", "Module Name (A-Z)"};
            String c = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort", JOptionPane.QUESTION_MESSAGE, null, opts, currentClassSort);
            if(c != null) { currentClassSort = c; sortBtn.setText("Sort: " + c); loadClasses(classModel); }
        };

        Runnable onClear = () -> {
            searchField.setText(""); currentClassSearch = "";
            currentClassFilter = "All Statuses"; filterBtn.setText("Filter: All Statuses");
            currentClassSort = "Class Code (Asc)"; sortBtn.setText("Sort: Class Code (Asc)");
            loadClasses(classModel);
        };

        topContainer.add(createSearchAndFilterPanel(searchField, onSearch, filterBtn, onFilter, sortBtn, onSort, onClear));
        panel.add(topContainer, BorderLayout.NORTH);

        // 3. Table
        JTable table = new JTable(classModel);
        styleTable(table);
        // Hide hidden module code column
        table.removeColumn(table.getColumnModel().getColumn(3));
        
        // Custom Renderer for Status (Green/Red)
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean isSel, boolean hasFoc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, isSel, hasFoc, r, c);
                setHorizontalAlignment(CENTER);
                if("Enrolled".equals(v)) {
                    setForeground(new Color(34, 139, 34)); // Forest Green
                    setFont(getFont().deriveFont(Font.BOLD));
                    setText("✔ Enrolled");
                } else {
                    setForeground(Color.GRAY);
                    setFont(getFont().deriveFont(Font.PLAIN));
                    setText("Available");
                }
                return comp;
            }
        });

        loadClasses(classModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        // --- Logic ---
        refreshBtn.addActionListener(e -> {
            loadClasses(classModel);
            JOptionPane.showMessageDialog(this, "Class list refreshed.");
        });

        registerBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a class."); return; }
            
            String classCode = (String) classModel.getValueAt(row, 0);
            String status = (String) classModel.getValueAt(row, 2);
            
            if (status.equals("Enrolled")) {
                showError("You are already enrolled in this class.");
                return;
            }
            
            updateEnrollment(classCode, true);
            loadClasses(classModel); 
            JOptionPane.showMessageDialog(this, "Successfully registered for " + classCode);
        });

        unenrollBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1) { JOptionPane.showMessageDialog(this, "Please select a class."); return; }

            String classCode = (String) classModel.getValueAt(row, 0);
            String status = (String) classModel.getValueAt(row, 2);
            // Retrieve hidden ModCode
            String modCode = (String) table.getModel().getValueAt(table.convertRowIndexToModel(row), 3);

            if (!status.equals("Enrolled")) {
                showError("You are not enrolled in this class.");
                return;
            }

            // Validation: Check for submissions
            List<String[]> subs = DataManager.readData(SUBMISSIONS_FILE);
            List<String[]> assess = DataManager.readData(DataManager.ASSESSMENTS_FILE);
            List<String> submittedAssessments = new ArrayList<>();
            
            for(String[] a : assess) {
                if(a.length >= 2 && a[1].equals(modCode)) {
                    for(String[] s : subs) {
                        if(s.length >= 2 && s[0].equals(a[0]) && s[1].equals(student.getId())) {
                            submittedAssessments.add(a[2]); // Add assessment name
                        }
                    }
                }
            }

            if(!submittedAssessments.isEmpty()) {
                showError("Cannot unenroll! You have already submitted:\n- " + String.join("\n- ", submittedAssessments));
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, 
                "Unenroll from " + classCode + "?", 
                "Confirm Unenrollment", JOptionPane.YES_NO_OPTION);
            
            if(confirm == JOptionPane.YES_OPTION) {
                updateEnrollment(classCode, false);
                loadClasses(classModel);
                JOptionPane.showMessageDialog(this, "Unenrolled from " + classCode);
            }
        });
        
        return panel;
    }

    // ==========================================
    // TAB 2: SUBMIT ASSESSMENTS (MULTI-TABLE)
    // ==========================================
    private JPanel createSubmitPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Top Container: Management + Generic Toolbar
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // A. Management Block
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Assessment Actions"));
        actionPanel.setBackground(new Color(250, 250, 250));

        JButton uploadBtn = createStyledButton("Upload Submission", new Color(100, 149, 237));
        JButton refreshBtn = createStyledButton("Refresh All", new Color(60, 179, 113));

        actionPanel.add(uploadBtn);
        actionPanel.add(refreshBtn);
        
        topContainer.add(actionPanel);
        topContainer.add(Box.createVerticalStrut(10));
        
        // B. Search
        JTextField searchField = new JTextField(20);
        Runnable onSearch = () -> { currentSubmitSearch = searchField.getText().trim(); rebuildSubmissionTables(); };
        Runnable onClear = () -> { searchField.setText(""); currentSubmitSearch = ""; rebuildSubmissionTables(); };
        topContainer.add(createSearchAndFilterPanel(searchField, onSearch, null, null, null, null, onClear));

        panel.add(topContainer, BorderLayout.NORTH);

        // 2. Dynamic Content (Scrollable List of Tables)
        dynamicSubmissionContent = new JPanel();
        dynamicSubmissionContent.setLayout(new BoxLayout(dynamicSubmissionContent, BoxLayout.Y_AXIS));
        
        JScrollPane mainScroll = new JScrollPane(dynamicSubmissionContent);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(mainScroll, BorderLayout.CENTER);

        // Initial Build
        rebuildSubmissionTables();

        // --- Logic ---
        refreshBtn.addActionListener(e -> rebuildSubmissionTables());

        uploadBtn.addActionListener(e -> {
            // Find which table has a selection
            JTable selectedTable = null;
            Component[] comps = dynamicSubmissionContent.getComponents();
            for(Component c : comps) {
                if(c instanceof JPanel) {
                    JScrollPane sp = (JScrollPane)((JPanel)c).getComponent(1); // Index 1 is ScrollPane
                    JTable t = (JTable) sp.getViewport().getView();
                    if(t.getSelectedRow() != -1) {
                        selectedTable = t;
                        break;
                    }
                }
            }

            if(selectedTable == null) {
                showError("Please select an assessment from one of the tables below.");
                return;
            }

            int row = selectedTable.getSelectedRow();
            String status = (String) selectedTable.getValueAt(row, 4);
            if(status.contains("Submitted")) { showError("You have already submitted this assessment."); return; }

            String assessID = (String) selectedTable.getValueAt(row, 0);
            String assessName = (String) selectedTable.getValueAt(row, 2);

            int confirm = JOptionPane.showConfirmDialog(this, "Confirm submission for " + assessName + "?", "Submit", JOptionPane.YES_NO_OPTION);
            
            if(confirm == JOptionPane.YES_OPTION) {
                String date = LocalDate.now().toString();
                String line = assessID + "," + student.getId() + "," + date + ",Submitted";
                DataManager.appendData(SUBMISSIONS_FILE, line);
                JOptionPane.showMessageDialog(this, "Assessment Submitted Successfully!");
                rebuildSubmissionTables();
            }
        });

        return panel;
    }

    private void rebuildSubmissionTables() {
        dynamicSubmissionContent.removeAll();
        
        // 1. Get Enrolled Classes
        List<String> enrolledClassIds = student.getEnrolledClassIDs();
        List<String[]> classes = DataManager.readData(DataManager.CLASSES_FILE);
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);
        
        List<String[]> assessments = DataManager.readData(DataManager.ASSESSMENTS_FILE);
        List<String[]> submissions = DataManager.readData(SUBMISSIONS_FILE);
        
        String q = currentSubmitSearch.toLowerCase();

        for (String cid : enrolledClassIds) {
            // Find match in classes file
            String modCode = null;
            for(String[] c : classes) { if(c.length >= 2 && c[0].equals(cid)) { modCode = c[1]; break; } }
            
            if(modCode == null) continue;

            // Find module name
            String modName = modCode;
            for(String[] m : modules) { if(m.length>=2 && m[0].equals(modCode)) { modName = m[1]; break; } }

            // Filter assessments for this module
            List<String[]> classAssessments = new ArrayList<>();
            for(String[] a : assessments) {
                if(a.length >= 4 && a[1].equals(modCode)) {
                    if(q.isEmpty() || a[2].toLowerCase().contains(q) || a[3].toLowerCase().contains(q)) {
                         classAssessments.add(a);
                    }
                }
            }
            
            if(classAssessments.isEmpty()) continue; // Skip empty tables

            // Create Table Panel
            JPanel classPanel = new JPanel(new BorderLayout());
            classPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 20, 0),
                new LineBorder(Color.LIGHT_GRAY, 1, true)
            ));
            classPanel.setMaximumSize(new Dimension(2000, 200));  // Limit Height
            classPanel.setPreferredSize(new Dimension(800, 200));

            // Header for Class Table
            JLabel header = new JLabel("  " + cid + " - " + modName + " (" + modCode + ")");
            header.setOpaque(true);
            header.setBackground(new Color(240, 240, 240));
            header.setFont(new Font("Arial", Font.BOLD, 14));
            header.setPreferredSize(new Dimension(100, 30));
            classPanel.add(header, BorderLayout.NORTH);

            DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Module", "Assessment Name", "Type", "Status"}, 0) {
                 @Override public boolean isCellEditable(int r, int c) { return false; }
            };

            for(String[] a : classAssessments) {
                String status = "Pending";
                for(String[] s : submissions) {
                    if(s.length >= 2 && s[0].equals(a[0]) && s[1].equals(student.getId())) {
                        status = "Submitted"; break;
                    }
                }
                model.addRow(new Object[]{a[0], a[1], a[2], a[3], status});
            }

            JTable table = new JTable(model);
            styleTable(table);
            table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
                 @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean isSel, boolean hasFoc, int r, int c) {
                     Component comp = super.getTableCellRendererComponent(t, v, isSel, hasFoc, r, c);
                     setHorizontalAlignment(CENTER);
                     if(v.toString().equals("Submitted")) { setForeground(new Color(40, 167, 69)); setText("✔ Submitted"); }
                     else { setForeground(Color.RED); setText("✖ Pending"); }
                     return comp;
                 }
            });

            classPanel.add(new JScrollPane(table), BorderLayout.CENTER);
            dynamicSubmissionContent.add(classPanel);
        }

        dynamicSubmissionContent.revalidate();
        dynamicSubmissionContent.repaint();
    }

    // ==========================================
    // TAB 3: MY RESULTS
    // ==========================================
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Top Container: Management + Generic Toolbar
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // A. Management Block
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Result Actions"));
        actionPanel.setBackground(new Color(250, 250, 250));

        JButton refreshBtn = createStyledButton("Refresh Results", new Color(60, 179, 113));
        JButton displayTranscriptBtn = createStyledButton("Show Transcript", new Color(70, 130, 180));
        
        actionPanel.add(refreshBtn);
        actionPanel.add(displayTranscriptBtn);
        topContainer.add(actionPanel);
        topContainer.add(Box.createVerticalStrut(10));

        // B. Search
        JTextField searchField = new JTextField(20);
        
        DefaultTableModel gradedModel = new DefaultTableModel(new String[]{"Module", "Assessment", "Marks", "Grade", "Feedback"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        DefaultTableModel ungradedModel = new DefaultTableModel(new String[]{"Module", "Assessment", "Submitted On", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        Runnable onSearch = () -> { currentResultSearch = searchField.getText().trim(); loadResults(gradedModel, ungradedModel); };
        Runnable onClear = () -> { searchField.setText(""); currentResultSearch = ""; loadResults(gradedModel, ungradedModel); };

        topContainer.add(createSearchAndFilterPanel(searchField, onSearch, null, null, null, null, onClear));
        panel.add(topContainer, BorderLayout.NORTH);

        // 2. Data Panel (Two Tables)
        JPanel dataPanel = new JPanel();
        dataPanel.setLayout(new BoxLayout(dataPanel, BoxLayout.Y_AXIS));

        // Table 1: Graded
        JTable gradedTable = new JTable(gradedModel);
        styleTable(gradedTable);
        dataPanel.add(createTablePanel("Graded Assessments", gradedTable));
        
        dataPanel.add(Box.createVerticalStrut(20));

        // Table 2: Ungraded
        JTable ungradedTable = new JTable(ungradedModel);
        styleTable(ungradedTable);
        dataPanel.add(createTablePanel("Pending Grading (Ungraded)", ungradedTable));

        JScrollPane scroll = new JScrollPane(dataPanel);
        // Increases scrolling speed
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);

        // Logic
        loadResults(gradedModel, ungradedModel);
        
        refreshBtn.addActionListener(e -> {
            loadResults(gradedModel, ungradedModel);
            JOptionPane.showMessageDialog(this, "Results Refreshed.");
        });
        
        // Changed action to open dialog
        displayTranscriptBtn.addActionListener(e -> showTranscriptDialog());

        return panel;
    }
    
    private JPanel createTablePanel(String title, JTable table) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        // Force height so both show
        p.setPreferredSize(new Dimension(800, 200)); 
        return p;
    }

    // ==========================================
    // TAB 4: FEEDBACK (Modern UI Update)
    // ==========================================
    private JPanel createFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 1. Left: Form
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(new Color(245, 245, 245));
        formContainer.setBorder(BorderFactory.createTitledBorder("Compose Feedback"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> lecturerBox = new JComboBox<>();
        // loadLecturers called later to ensure counts are fresh
        JTextArea commentArea = new JTextArea(8, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true); // Better wrapping
        commentArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        gbc.gridx=0; gbc.gridy=0; formContainer.add(new JLabel("Select Lecturer:"), gbc);
        gbc.gridx=0; gbc.gridy=1; formContainer.add(lecturerBox, gbc);
        
        gbc.gridx=0; gbc.gridy=2; formContainer.add(new JLabel("Message:"), gbc);
        gbc.gridx=0; gbc.gridy=3; formContainer.add(new JScrollPane(commentArea), gbc);

        JButton sendBtn = createStyledButton("Send Feedback", THEME_COLOR);
        gbc.gridx=0; gbc.gridy=4; formContainer.add(sendBtn, gbc);

        // 2. Right: Modern History Panel
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBorder(BorderFactory.createTitledBorder("Feedback History"));
        
        // Header with Refresh
        JPanel histHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshChatBtn = createStyledButton("Refresh Chat", new Color(100, 149, 237));
        histHeader.add(refreshChatBtn);
        rightWrapper.add(histHeader, BorderLayout.NORTH);

        // Scrollable Chat Container
        JPanel chatContainer = new JPanel();
        chatContainer.setLayout(new BoxLayout(chatContainer, BoxLayout.Y_AXIS));
        chatContainer.setBackground(Color.WHITE);
        
        JScrollPane histScroll = new JScrollPane(chatContainer);
        histScroll.getVerticalScrollBar().setUnitIncrement(16);
        rightWrapper.add(histScroll, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formContainer, rightWrapper);
        split.setDividerLocation(400);
        panel.add(split, BorderLayout.CENTER);

        // Logic
        Runnable refreshAll = () -> {
            // Keep selection if possible
            String currentSel = (String) lecturerBox.getSelectedItem();
            loadLecturers(lecturerBox); // Reloads counts
            if(currentSel != null) {
                // Try to re-select based on ID
                String id = currentSel.split(":")[0];
                for(int i=0; i<lecturerBox.getItemCount(); i++) {
                    if(lecturerBox.getItemAt(i).startsWith(id)) {
                        lecturerBox.setSelectedIndex(i);
                        break; 
                    }
                }
            }
            
            String sel = (String) lecturerBox.getSelectedItem();
            String lectId = (sel != null) ? sel.split(":")[0] : null;
            loadCommentHistoryModern(chatContainer, lectId);
        };

        // Initial Load
        refreshAll.run();
        
        // Listeners
        refreshChatBtn.addActionListener(e -> refreshAll.run());
        
        lecturerBox.addActionListener(e -> {
            String sel = (String) lecturerBox.getSelectedItem();
            String lectId = (sel != null) ? sel.split(":")[0] : null;
            loadCommentHistoryModern(chatContainer, lectId);
        });

        sendBtn.addActionListener(e -> {
            String selectedLecturer = (String) lecturerBox.getSelectedItem();
            String comment = commentArea.getText().trim();
            
            if (selectedLecturer != null && !comment.isEmpty()) {
                String lectId = selectedLecturer.split(":")[0];
                // Format: LecturerID,StudentID,Comment,Reply
                String line = lectId + "," + student.getId() + "," + comment.replace(",", "|").replace("\n", "~");
                DataManager.appendData(COMMENTS_FILE, line);
                JOptionPane.showMessageDialog(this, "Comment sent successfully!");
                commentArea.setText("");
                refreshAll.run();
            } else {
                showError("Please select a lecturer and write a message.");
            }
        });

        return panel;
    }

    // ==========================================
    // TAB 5: PROFILE (Modern UI Update)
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
        
        // 3. Header Banner (Orange Theme)
        JPanel headerBanner = new JPanel(new BorderLayout());
        headerBanner.setBackground(THEME_COLOR); 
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
                g2.setColor(THEME_COLOR);
                g2.fillOval(15, 15, 90, 90);
                
                // Initials
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 40));
                String initials = student.getName().length() > 0 ? student.getName().substring(0, 1).toUpperCase() : "S";
                FontMetrics fm = g2.getFontMetrics();
                int x = (120 - fm.stringWidth(initials)) / 2;
                int y = ((120 - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(initials, x, y);
            }
        };
        avatarPanel.setPreferredSize(new Dimension(120, 120));
        avatarPanel.setOpaque(false);
        
        // Wrapper for Centering Avatar using GridBagLayout
        JPanel avatarWrapper = new JPanel(new GridBagLayout());
        avatarWrapper.setBackground(THEME_COLOR);
        avatarWrapper.add(avatarPanel);
        
        headerBanner.add(avatarWrapper, BorderLayout.CENTER);
        cardObj.add(headerBanner);

        // 5. User Details
        JPanel detailsPanel = new JPanel(new GridLayout(6, 1, 10, 15));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        addModernInfoRow(detailsPanel, "FULL NAME", student.getName());
        addModernInfoRow(detailsPanel, "ROLE", "Student");
        addModernInfoRow(detailsPanel, "USER ID", student.getId());
        addModernInfoRow(detailsPanel, "EMAIL ADDRESS", student.getEmail());
        addModernInfoRow(detailsPanel, "PHONE NUMBER", student.getPhone());
        
        cardObj.add(detailsPanel);
        
        // 6. Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton editProfileBtn = createStyledButton("Edit My Profile", THEME_COLOR);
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
        dialog.setSize(450, 450);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);
        
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(245, 245, 245));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5); gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField nameF = new JTextField(student.getName(), 20);
        JPasswordField passF = new JPasswordField(student.getPassword(), 20);
        JTextField emailF = new JTextField(student.getEmail(), 20);
        JTextField phoneF = new JTextField(student.getPhone(), 20);
        
        int y=0;
        addDialogRow(form, gbc, y++, "Full Name:", nameF);
        addDialogRow(form, gbc, y++, "Password:", passF);
        addDialogRow(form, gbc, y++, "Email:", emailF);
        addDialogRow(form, gbc, y++, "Phone:", phoneF);
        
        JButton save = createStyledButton("Save Changes", new Color(60, 179, 113));
        save.addActionListener(e -> {
            String name = nameF.getText().trim();
            String pass = new String(passF.getPassword()).trim();
            String email = emailF.getText().trim();
            String phone = phoneF.getText().trim();

            if(name.isEmpty() || pass.isEmpty()) {
                showError("Name and Password cannot be empty."); return;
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
            
            student.setName(name);
            student.setPassword(pass);
            student.setEmail(email);
            student.setPhone(phone);
            
            // Update File
            List<String[]> all = DataManager.readData(DataManager.USERS_FILE);
            List<String> newLines = new ArrayList<>();
            for(String[] u : all) {
                if(u[0].equals(student.getId())) {
                    String[] newU = Arrays.copyOf(u, u.length);
                    newU[2] = student.getPassword();
                    newU[3] = student.getName();
                    newU[5] = student.getEmail();
                    newU[6] = student.getPhone();
                    newLines.add(String.join(",", newU));
                } else {
                    newLines.add(String.join(",", u));
                }
            }
            DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
            JOptionPane.showMessageDialog(this, "Profile Updated!");
            
            // Refresh Profile Tab
            tabbedPane.setComponentAt(4, createProfilePanel());
            dialog.dispose();
        });
        
        JPanel btnP = new JPanel(); btnP.setBackground(new Color(245,245,245)); btnP.add(save);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnP, BorderLayout.SOUTH);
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

    // ==========================================
    // LOGIC & DATA LOADERS
    // ==========================================

    private void loadClasses(DefaultTableModel model) {
        model.setRowCount(0);
        List<String[]> classes = DataManager.readData(DataManager.CLASSES_FILE);
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);
        List<String> myClasses = student.getEnrolledClassIDs();
        String q = currentClassSearch.toLowerCase();
        
        List<String[]> displayList = new ArrayList<>();

        for (String[] c : classes) {
            // Check if matches search
            if (c.length >= 2) {
                String modName = c[1];
                // Find Module Name
                for(String[] m : modules) {
                    if(m.length>=2 && m[0].equals(c[1])) { modName = m[1]; break; }
                }

                if(q.isEmpty() || c[0].toLowerCase().contains(q) || modName.toLowerCase().contains(q)) {
                     String status = myClasses.contains(c[0]) ? "Enrolled" : "Available";
                     if(currentClassFilter.equals("All Statuses") || status.equals(currentClassFilter)) {
                         // Add row: ClassCode, ModName, Status, HIDDEN_MOD_CODE
                         displayList.add(new String[]{c[0], modName, status, c[1]});
                     }
                }
            }
        }

        // Sorting
        Comparator<String[]> comp;
        if(currentClassSort.equals("Module Name (A-Z)")) comp = Comparator.comparing(r -> r[1]);
        else comp = Comparator.comparing(r -> r[0]); 
        
        displayList.sort(comp);

        for(String[] r : displayList) {
            model.addRow(r);
        }
    }

    private void updateEnrollment(String classCode, boolean isAdd) {
        List<String[]> allUsers = DataManager.readData(DataManager.USERS_FILE);
        List<String> newLines = new ArrayList<>();
        
        for (String[] u : allUsers) {
            if (u[0].equals(student.getId())) {
                List<String> currentClasses = student.getEnrolledClassIDs();
                
                if(isAdd) {
                    if (!currentClasses.contains(classCode)) currentClasses.add(classCode);
                } else {
                    currentClasses.remove(classCode);
                }
                
                student.setEnrolledClassIDs(currentClasses);
                
                String classString = String.join(";", currentClasses);
                if(classString.isEmpty()) classString = "NONE";

                List<String> parts = new ArrayList<>(Arrays.asList(u));
                if (parts.size() <= 9) parts.add(classString); // Add if missing
                else parts.set(9, classString); // Update if exists
                
                newLines.add(String.join(",", parts));
            } else {
                newLines.add(String.join(",", u));
            }
        }
        DataManager.overwriteFile(DataManager.USERS_FILE, newLines);
    }

    private void loadResults(DefaultTableModel gradedModel, DefaultTableModel ungradedModel) {
        gradedModel.setRowCount(0);
        ungradedModel.setRowCount(0);
        
        String q = currentResultSearch.toLowerCase();
        
        // 1. Data Sources
        List<String[]> results = DataManager.readData(DataManager.RESULTS_FILE);
        List<String[]> submissions = DataManager.readData(SUBMISSIONS_FILE);
        List<String[]> assessments = DataManager.readData(DataManager.ASSESSMENTS_FILE);
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);

        // Helper Map: AssessID -> {Name, ModCode}
        Map<String, String[]> assessMap = new HashMap<>();
        for(String[] a : assessments) {
            if(a.length >= 3) assessMap.put(a[0], new String[]{a[2], a[1]});
        }
        
        // Helper Map: ModCode -> ModName
        Map<String, String> modNameMap = new HashMap<>();
        for(String[] m : modules) {
            if(m.length >=2) modNameMap.put(m[0], m[1]);
        }

        // 2. Process Graded Results
        // Results File: StudentID, ModuleID, AssessmentName(ID?), Marks, Grade, Feedback
        // Note: LecturerDashboard saves as: sid, modID, assessID, marks, grade, feedback
        Set<String> gradedAssessmentIDs = new HashSet<>();

        for(String[] r : results) {
            if(r.length >= 6 && r[0].equals(student.getId())) {
                String assessID = r[2]; // Saved as ID
                String marks = r[3];
                String grade = r[4];
                String feedback = r[5];
                
                String[] meta = assessMap.getOrDefault(assessID, new String[]{"Unknown", "Unknown"});
                String assessName = meta[0];
                String modCode = meta[1];
                String modName = modNameMap.getOrDefault(modCode, modCode);

                if(q.isEmpty() || assessName.toLowerCase().contains(q) || modName.toLowerCase().contains(q)) {
                    gradedModel.addRow(new Object[]{modName, assessName, marks, grade, feedback});
                }
                gradedAssessmentIDs.add(assessID);
            }
        }

        // 3. Process Ungraded (Pending) Submissions
        // Submissions File: AssessID, StudentID, Date, Status
        for(String[] s : submissions) {
            if(s.length >= 2 && s[1].equals(student.getId())) {
                String assessID = s[0];
                
                // If it's already in the graded list, skip it here
                if(gradedAssessmentIDs.contains(assessID)) continue;
                
                String date = (s.length > 2) ? s[2] : "-";
                // String status = (s.length > 3) ? s[3] : "Submitted"; 
                
                String[] meta = assessMap.getOrDefault(assessID, new String[]{"Unknown", "Unknown"});
                String assessName = meta[0];
                String modCode = meta[1];
                String modName = modNameMap.getOrDefault(modCode, modCode);

                 if(q.isEmpty() || assessName.toLowerCase().contains(q) || modName.toLowerCase().contains(q)) {
                    ungradedModel.addRow(new Object[]{modName, assessName, date, "Pending Grading"});
                }
            }
        }
    }

    private void loadLecturers(JComboBox<String> box) {
        box.removeAllItems();
        List<String[]> users = DataManager.readData(DataManager.USERS_FILE);
        List<String[]> comments = DataManager.readData(COMMENTS_FILE);
        
        for (String[] u : users) {
             if (u.length >= 9 && u[8].equals("Lecturer")) {
                // Count messages for this lecturer and current student
                long count = comments.stream()
                    .filter(c -> c.length >= 2 && c[0].equals(u[0]) && c[1].equals(student.getId()))
                    .count();
                
                box.addItem(u[0] + ": " + u[3] + " (" + count + " msgs)");
            }
        }
    }
    
    private void loadCommentHistoryModern(JPanel container, String filterLecturerId) {
        container.removeAll();
        if(filterLecturerId == null) {
            container.revalidate(); container.repaint(); return;
        }

        List<String[]> comments = DataManager.readData(COMMENTS_FILE);
        boolean found = false;
        
        for(String[] c : comments) {
            // Check if matches student AND selected lecturer
            if(c.length >= 3 && c[1].equals(student.getId()) && c[0].equals(filterLecturerId)) {
                found = true;
                String msg = c[2].replace("|", ",").replace("~", "\n");
                String reply = (c.length > 3) ? c[3].replace("|", ",").replace("~", "\n") : null;
                
                // --- Message Card ---
                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBackground(new Color(250, 250, 252));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                // Ensure card stretches horizontally in the container
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200)); 
                card.setAlignmentX(Component.LEFT_ALIGNMENT);

                // Student Message Section
                JLabel metaLbl = new JLabel("Me:");
                metaLbl.setFont(new Font("Arial", Font.BOLD, 12));
                metaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                JTextArea msgArea = new JTextArea(msg);
                msgArea.setLineWrap(true);
                msgArea.setWrapStyleWord(true);
                msgArea.setEditable(false);
                msgArea.setOpaque(false);
                msgArea.setFont(new Font("Arial", Font.PLAIN, 13));
                msgArea.setAlignmentX(Component.LEFT_ALIGNMENT);

                card.add(metaLbl);
                card.add(Box.createVerticalStrut(2));
                card.add(msgArea);
                
                // Reply Section
                card.add(Box.createVerticalStrut(8));
                
                if(reply != null && !reply.equals("-") && !reply.isEmpty()) {
                    JPanel replyContainer = new JPanel(new BorderLayout());
                    replyContainer.setBackground(new Color(225, 240, 255)); // Light Blue BG
                    replyContainer.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                    replyContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

                    JLabel replyMeta = new JLabel(filterLecturerId + ":");
                    replyMeta.setFont(new Font("Arial", Font.BOLD, 11));
                    replyMeta.setForeground(new Color(0, 50, 100));

                    JTextArea replyArea = new JTextArea(reply);
                    replyArea.setLineWrap(true);
                    replyArea.setWrapStyleWord(true);
                    replyArea.setEditable(false);
                    replyArea.setOpaque(false);
                    replyArea.setFont(new Font("Arial", Font.PLAIN, 13));
                    replyArea.setForeground(new Color(0, 50, 100));
                    
                    replyContainer.add(replyMeta, BorderLayout.NORTH);
                    replyContainer.add(replyArea, BorderLayout.CENTER);
                    
                    card.add(replyContainer);
                } else {
                    JLabel pending = new JLabel("(No reply from " + filterLecturerId + " yet)");
                    pending.setFont(new Font("Arial", Font.ITALIC, 11));
                    pending.setForeground(Color.GRAY);
                    pending.setAlignmentX(Component.LEFT_ALIGNMENT);
                    card.add(pending);
                }
                
                container.add(card);
            }
        }
        
        if (!found) {
            JLabel empty = new JLabel("No conversation history with " + filterLecturerId);
            empty.setBorder(BorderFactory.createEmptyBorder(20,20,0,0));
            container.add(empty);
        }
        
        container.revalidate();
        container.repaint();
    }
    
    // ==========================================
    // TRANSCRIPT UI LOGIC
    // ==========================================
    
    private void showTranscriptDialog() {
        JDialog dialog = new JDialog(this, "Academic Transcript", true);
        dialog.setSize(750, 850);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // 1. Header Section
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

        JLabel logo = new JLabel("APU ACADEMIC PORTAL");
        logo.setFont(new Font("Times New Roman", Font.BOLD, 24));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("UNOFFICIAL TRANSCRIPT OF RECORDS");
        subtitle.setFont(new Font("Arial", Font.BOLD, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(logo);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);
        headerPanel.add(Box.createVerticalStrut(25));

        // Student Info Grid
        JPanel infoGrid = new JPanel(new GridLayout(3, 2, 10, 5));
        infoGrid.setBackground(Color.WHITE);
        infoGrid.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        addTranscriptInfo(infoGrid, "Student Name:", student.getName().toUpperCase());
        addTranscriptInfo(infoGrid, "Student ID:", student.getId());
        addTranscriptInfo(infoGrid, "Date Generated:", LocalDate.now().toString());
        
        headerPanel.add(infoGrid);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // 2. Content Section (Grades table)
        // Data Calculation
        List<String[]> results = DataManager.readData(DataManager.RESULTS_FILE);
        List<String[]> assessments = DataManager.readData(DataManager.ASSESSMENTS_FILE);
        List<String[]> modules = DataManager.readData(DataManager.MODULES_FILE);
        
        // Map ModID -> ModName
        Map<String, String> modNames = new HashMap<>();
        for(String[] m : modules) if(m.length >= 2) modNames.put(m[0], m[1]);
        
        // Map AssessID -> ModID & Name
        Map<String, String> assessToMod = new HashMap<>();
        Map<String, String> assessToName = new HashMap<>();
        for(String[] a : assessments) {
            if(a.length >= 3) {
                assessToMod.put(a[0], a[1]);
                assessToName.put(a[0], a[2]);
            }
        }

        DefaultTableModel tModel = new DefaultTableModel(new String[]{"Module", "Assessment", "Mark", "Grade", "Point"}, 0) {
             @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        double totalPoints = 0;
        int count = 0;
        
        for(String[] r : results) {
            if(r.length >= 6 && r[0].equals(student.getId())) {
                String assessID = r[2];
                String markStr = r[3];
                String grade = r[4];
                
                String modID = assessToMod.getOrDefault(assessID, "UNK");
                String modName = modNames.getOrDefault(modID, modID);
                String assessName = assessToName.getOrDefault(assessID, assessID);
                
                double points = convertGradeToPoints(grade);
                if(points >= 0) {
                    totalPoints += points;
                    count++;
                }

                tModel.addRow(new Object[]{modName + " (" + modID + ")", assessName, markStr, grade, String.format("%.2f", points)});
            }
        }
        
        double cgpa = (count > 0) ? totalPoints / count : 0.00;

        JTable table = new JTable(tModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(230, 230, 230));
        
        // Format columns
        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRender);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRender);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRender);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));
        scroll.getViewport().setBackground(Color.WHITE);
        dialog.add(scroll, BorderLayout.CENTER);

        // 3. Footer (Summary Stats)
        JPanel footer = new JPanel(new GridLayout(1, 2));
        footer.setBackground(new Color(252, 252, 252));
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));

        JPanel statsLeft = new JPanel(new GridLayout(2, 1));
        statsLeft.setOpaque(false);
        statsLeft.add(new JLabel("Total Graded Items: " + count));
        statsLeft.add(new JLabel("Academic Status: " + (cgpa >= 2.0 ? "Active (Good Standing)" : "Probation")));
        
        JLabel cgpaLbl = new JLabel("CGPA: " + String.format("%.2f", cgpa));
        cgpaLbl.setFont(new Font("Arial", Font.BOLD, 28));
        cgpaLbl.setForeground(new Color(60, 60, 60));
        cgpaLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        
        footer.add(statsLeft);
        footer.add(cgpaLbl);
        
        JButton closeBtn = createStyledButton("Close Window", new Color(80, 80, 80));
        closeBtn.setPreferredSize(new Dimension(150, 35));
        closeBtn.addActionListener(e -> dialog.dispose());
        
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(footer, BorderLayout.CENTER);
        
        JPanel btnWrap = new JPanel();
        btnWrap.setBackground(Color.WHITE);
        btnWrap.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        btnWrap.add(closeBtn);
        bottomContainer.add(btnWrap, BorderLayout.SOUTH);
        
        dialog.add(bottomContainer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void addTranscriptInfo(JPanel p, String title, String val) {
        JLabel t = new JLabel(title);
        t.setFont(new Font("Arial", Font.PLAIN, 12));
        t.setForeground(Color.GRAY);
        p.add(t);
        
        JLabel v = new JLabel(val);
        v.setFont(new Font("Arial", Font.BOLD, 13));
        p.add(v);
    }

    private double convertGradeToPoints(String grade) {
        if(grade == null) return 0.0;
        switch(grade.toUpperCase()) {
            case "A+": case "A": return 4.0;
            case "A-": return 3.7;
            case "B+": return 3.3;
            case "B":  return 3.0;
            case "B-": return 2.7;
            case "C+": return 2.3;
            case "C":  return 2.0;
            case "C-": return 1.7;
            case "D+": return 1.3;
            case "D":  return 1.0;
            default: return 0.0; // F or others
        }
    }


    // ==========================================
    // UI HELPERS
    // ==========================================

    private JButton createStyledButton(String t, Color c) {
        JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12)); b.setFocusPainted(false);
        return b;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setGridColor(Color.LIGHT_GRAY);
        table.setShowGrid(true);
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }

    private JPanel createSearchAndFilterPanel(JTextField searchField, Runnable onSearch, 
                                            JButton filterBtn, Runnable onFilter, 
                                            JButton sortBtn, Runnable onSort, 
                                            Runnable onClear) {
        JPanel container = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        container.setBackground(new Color(245, 245, 245));
        container.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        if(sortBtn != null) {
            sortBtn.addActionListener(e -> onSort.run());
            container.add(sortBtn);
        }

        if(filterBtn != null) {
             filterBtn.addActionListener(e -> onFilter.run());
             container.add(filterBtn);
        }

        container.add(new JLabel(" Search:"));
        searchField.setPreferredSize(new Dimension(150, 30));
        container.add(searchField);
        
        JButton sBtn = createStyledButton("Go", new Color(100, 149, 237));
        sBtn.addActionListener(e -> onSearch.run());
        container.add(sBtn);
        
        if(onClear != null) {
            JButton cBtn = createStyledButton("Clear", new Color(220, 53, 69));
            cBtn.addActionListener(e -> onClear.run());
            container.add(cBtn);
        }

        return container;
    }
}