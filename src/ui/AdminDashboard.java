// src/ui/AdminDashboard.java
package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(250, 250, 255)); // Light neutral background

        JLabel titleLabel = new JLabel("Welcome to the Admin Panel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(44, 62, 80));
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(25));

        // Buttons with individual theme colors
        JButton viewMarksBtn = createStyledButton("📊 View Marks / Statistics", new Color(52, 152, 219), new Color(41, 128, 185));
        JButton viewTeachersBtn = createStyledButton("👩‍🏫 View Teachers", new Color(46, 204, 113), new Color(39, 174, 96));
        JButton exitBtn = createStyledButton("❌ Exit", new Color(231, 76, 60), new Color(192, 57, 43));

        // Button actions
        viewMarksBtn.addActionListener(e -> new ViewStudentSummaryUI().setVisible(true));
        viewTeachersBtn.addActionListener(e -> new ViewTeachersUI().setVisible(true));
        exitBtn.addActionListener(e -> System.exit(0));

        // Add buttons to panel
        mainPanel.add(viewMarksBtn);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(viewTeachersBtn);
        mainPanel.add(Box.createVerticalStrut(25));
        mainPanel.add(exitBtn);

        add(mainPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(320, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(hoverColor);
            }

            public void mouseExited(MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminDashboard::new);
    }
}
