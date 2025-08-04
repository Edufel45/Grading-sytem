package ui;

import javax.swing.*;
import model.Student;
import db.StudentDAO;
import java.awt.*;

public class AddStudentForm extends JFrame {

    private JTextField nameField, admissionNumberField, classField;

    public AddStudentForm() {
        setTitle("Add Student");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 10, 10));

        add(new JLabel("Full Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Admission Number:"));
        admissionNumberField = new JTextField();
        add(admissionNumberField);

        add(new JLabel("Class:"));
        classField = new JTextField();
        add(classField);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> saveStudent());
        add(saveBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
    }

    private void saveStudent() {
        String name = nameField.getText().trim();
        String admissionNumber = admissionNumberField.getText().trim();
        String studentClass = classField.getText().trim();

        if (name.isEmpty() || admissionNumber.isEmpty() || studentClass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        Student student = new Student(name, admissionNumber, studentClass);
        boolean success = false;

        try {
            success = StudentDAO.addStudent(student);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error occurred: " + ex.getMessage());
            return;
        }

        if (success) {
            JOptionPane.showMessageDialog(this, "Student added successfully.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add student. Please try again.");
        }
    }
}
