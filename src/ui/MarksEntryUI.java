package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class MarksEntryUI extends JFrame {
    public MarksEntryUI() {
        setTitle("Enter Marks");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));

        JTextField nameField = new JTextField();
        JTextField subjectField = new JTextField();
        JTextField classField = new JTextField();
        JTextField streamField = new JTextField();

        String[] exams = {"CAT", "Midterm", "Final"};
        JComboBox<String> examBox = new JComboBox<>(exams);

        JTextField marksField = new JTextField();

        JButton submitBtn = new JButton("Submit");

        panel.add(new JLabel("Student Name:")); panel.add(nameField);
        panel.add(new JLabel("Subject:")); panel.add(subjectField);
        panel.add(new JLabel("Class:")); panel.add(classField);
        panel.add(new JLabel("Stream:")); panel.add(streamField);
        panel.add(new JLabel("Exam Type:")); panel.add(examBox);
        panel.add(new JLabel("Marks:")); panel.add(marksField);
        panel.add(new JLabel("")); panel.add(submitBtn);

        submitBtn.addActionListener(e -> {
            String name = nameField.getText();
            String subject = subjectField.getText();
            String className = classField.getText();
            String stream = streamField.getText();
            String exam = (String) examBox.getSelectedItem();
            String marks = marksField.getText();

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "INSERT INTO marks (student_name, subject, class, stream, exam_type, score) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, name);
                stmt.setString(2, subject);
                stmt.setString(3, className);
                stmt.setString(4, stream);
                stmt.setString(5, exam);
                stmt.setInt(6, Integer.parseInt(marks));

                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, " Marks submitted!");
                stmt.close();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, " Error submitting marks.");
            }
        });

        add(panel);
        setVisible(true);
    }
}
