package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginUI extends JFrame {
    public LoginUI() {
        setTitle("Login");
        setSize(300, 180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField();

        JButton loginBtn = new JButton("Login");

        panel.add(userLabel);
        panel.add(userField);
        panel.add(passLabel);
        panel.add(passField);
        panel.add(new JLabel()); // spacer
        panel.add(loginBtn);

        add(panel);

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            System.out.println(" Trying login: username='" + user + "', password='" + pass + "'");

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "SELECT * FROM users WHERE username = ? AND password = ?")) {

                stmt.setString(1, user);
                stmt.setString(2, pass);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String role = rs.getString("role").toLowerCase();
                    System.out.println(" Login SUCCESS | Role: " + role);
                    JOptionPane.showMessageDialog(this, "Login Successful as " + role);

                    dispose();

                    switch (role) {
                        case "admin" -> new DashboardUI("admin");
                        case "teacher" -> new DashboardUI("teacher");
                        case "student" -> new DashboardUI("student");
                        default -> JOptionPane.showMessageDialog(this, "Unknown role: " + role);
                    }

                } else {
                    System.out.println(" Login failed");
                    JOptionPane.showMessageDialog(this, "Invalid credentials");
                }

                rs.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error");
            }
        });

        setVisible(true);
    }
}
