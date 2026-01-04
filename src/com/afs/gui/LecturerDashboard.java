package com.afs.gui;
import com.afs.model.Lecturer;
import javax.swing.*;

public class LecturerDashboard extends JFrame {
    public LecturerDashboard(Lecturer lecturer) {
        setTitle("Lecturer Dashboard - " + lecturer.getName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(new JLabel("Welcome Lecturer " + lecturer.getName(), SwingConstants.CENTER));
        setVisible(true);
    }
}