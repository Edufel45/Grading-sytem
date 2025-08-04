package ui;

import javax.swing.*;
import java.awt.*;
import model.Teacher;
import db.TeacherDAO;

public class AddTeacherForm extends JFrame {
    private JTextField nameField;
    private JTextField staffIdField;

    public AddTeacherForm() {
        setTitle("Add Teacher");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("Full Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Staff ID:"));
        staffIdField = new JTextField();
        add(staffIdField);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> saveTeacher());
        add(saveBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
    }

    private void saveTeacher() {
        String name = nameField.getText().trim();
        String staffId = staffIdField.getText().trim();

        if (name.isEmpty() || staffId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        Teacher teacher = new Teacher(name, staffId);
        boolean success = TeacherDAO.addTeacher(teacher);

        if (success) {
            JOptionPane.showMessageDialog(this, "Teacher added successfully.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add teacher. Try another staff ID.");
        }
    }
}
