package ui;

import javax.swing.*;
import java.awt.*;
import ui.ViewStudentSummaryUI;  // Make sure to import the correct one

public class DashboardUI extends JFrame {
    public DashboardUI(String role) {
        setTitle(role.toUpperCase() + " Dashboard");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));

        JLabel welcome = new JLabel("Welcome " + role.toUpperCase(), JLabel.CENTER);
        welcome.setFont(new Font("Arial", Font.BOLD, 16));

        JButton addMarksBtn = new JButton("➕ Enter Student Marks");
        JButton viewMarksBtn = new JButton("📊 View All Marks");

        // Add buttons based on role
        if (!role.equalsIgnoreCase("student")) {
            addMarksBtn.addActionListener(e -> new MarksEntryUI());
            panel.add(addMarksBtn);
        }

        viewMarksBtn.addActionListener(e -> new ViewStudentSummaryUI());  //  Corrected class name

        panel.add(viewMarksBtn);
        panel.add(welcome);

        add(panel);
        setVisible(true);
    }
}
