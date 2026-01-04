package com.afs.gui;
import com.afs.model.AcademicLeader;
import javax.swing.*;

public class AcademicLeaderDashboard extends JFrame {
    public AcademicLeaderDashboard(AcademicLeader leader) {
        setTitle("Academic Leader Dashboard - " + leader.getName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(new JLabel("Welcome Academic Leader " + leader.getName(), SwingConstants.CENTER));
        setVisible(true);
    }
}