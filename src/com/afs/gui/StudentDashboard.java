package com.afs.gui;
import com.afs.model.Student;
import javax.swing.*;

public class StudentDashboard extends JFrame {
    public StudentDashboard(Student student) {
        setTitle("Student Dashboard - " + student.getName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(new JLabel("Welcome Student " + student.getName(), SwingConstants.CENTER));
        setVisible(true);
    }
}