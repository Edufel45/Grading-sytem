package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Stack;
import java.util.Vector;

public class ViewTeachersUI extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private final Stack<String[]> undoStack = new Stack<>();
    private final Stack<String[]> redoStack = new Stack<>();

    public ViewTeachersUI() {
        setTitle("Teachers Manager");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Staff ID"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton addBtn = new JButton("\u2795 Add");
        JButton manageBtn = new JButton("\uD83D\uDEE0 Manage Assignments");
        JButton undoBtn = new JButton("Undo");
        JButton redoBtn = new JButton("Redo");

        // Style buttons
        addBtn.setBackground(new Color(60, 179, 113));       // Green
        addBtn.setForeground(Color.WHITE);
        manageBtn.setBackground(new Color(65, 105, 225));    // Royal Blue
        manageBtn.setForeground(Color.WHITE);
        undoBtn.setBackground(new Color(70, 130, 180));      // Steel Blue
        undoBtn.setForeground(Color.WHITE);
        redoBtn.setBackground(new Color(255, 140, 0));       // Dark Orange
        redoBtn.setForeground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout());
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        leftButtons.add(addBtn);
        leftButtons.add(manageBtn);
        rightButtons.add(undoBtn);
        rightButtons.add(redoBtn);

        top.add(leftButtons, BorderLayout.WEST);
        top.add(rightButtons, BorderLayout.EAST);

        addBtn.addActionListener(e -> showAddTeacherForm());
        manageBtn.addActionListener(e -> showManageTeacherDialog());
        undoBtn.addActionListener(e -> performUndo());
        redoBtn.addActionListener(e -> performRedo());

        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadTeachers();
        setVisible(true);
    }

    private void loadTeachers() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM teachers")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("staff_id")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load teachers.");
        }
    }

    private void showAddTeacherForm() {
        JTextField nameField = new JTextField();
        JTextField staffIdField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Staff ID:"));
        panel.add(staffIdField);

        int res = JOptionPane.showConfirmDialog(this, panel, "Add Teacher", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO teachers (name, staff_id) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nameField.getText().trim());
            stmt.setString(2, staffIdField.getText().trim());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Teacher added.");
            loadTeachers();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding teacher.");
            e.printStackTrace();
        }
    }

    private void showManageTeacherDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a teacher first.");
            return;
        }

        row = table.convertRowIndexToModel(row);
        int teacherId = (Integer) model.getValueAt(row, 0);
        String teacherName = (String) model.getValueAt(row, 1);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> list = new JList<>(listModel);
        loadAssignments(teacherId, listModel);

        JComboBox<String> subjectBox = new JComboBox<>(loadDropdown("subjects", "name"));
        JComboBox<String> classBox = new JComboBox<>(loadDropdown("classes", "name"));
        JComboBox<String> streamBox = new JComboBox<>(loadDropdown("streams", "name"));

        JButton add = new JButton("Add");
        JButton del = new JButton("Delete Selected");

        add.setBackground(new Color(60, 179, 113));
        add.setForeground(Color.WHITE);
        del.setBackground(new Color(220, 20, 60));
        del.setForeground(Color.WHITE);

        JPanel input = new JPanel(new GridLayout(4, 2, 5, 5));
        input.add(new JLabel("Subject:"));
        input.add(subjectBox);
        input.add(new JLabel("Class:"));
        input.add(classBox);
        input.add(new JLabel("Stream:"));
        input.add(streamBox);
        input.add(add);
        input.add(del);

        JPanel dialogPanel = new JPanel(new BorderLayout(10, 10));
        dialogPanel.add(new JLabel("Assignments for: " + teacherName), BorderLayout.NORTH);
        dialogPanel.add(new JScrollPane(list), BorderLayout.CENTER);
        dialogPanel.add(input, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "Manage Assignments", true);
        dialog.setContentPane(dialogPanel);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        add.addActionListener(e -> {
            String subject = (String) subjectBox.getSelectedItem();
            String cls = (String) classBox.getSelectedItem();
            String stream = (String) streamBox.getSelectedItem();

            if (subject == null || cls == null || stream == null) {
                JOptionPane.showMessageDialog(dialog, "Please select all fields.");
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("""
                     INSERT INTO teacher_subjects (teacher_id, subject, class, stream) VALUES (?, ?, ?, ?)
                 """)) {
                stmt.setInt(1, teacherId);
                stmt.setString(2, subject);
                stmt.setString(3, cls);
                stmt.setString(4, stream);
                stmt.executeUpdate();

                undoStack.push(new String[]{subject, cls, stream, String.valueOf(teacherId)});
                redoStack.clear();
                JOptionPane.showMessageDialog(dialog, "Assignment added.");
                loadAssignments(teacherId, listModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error assigning.");
                ex.printStackTrace();
            }
        });

        del.addActionListener(e -> {
            String selected = list.getSelectedValue();
            if (selected == null) return;

            String[] parts = selected.split(" - ");
            if (parts.length != 3) return;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("""
                     DELETE FROM teacher_subjects WHERE teacher_id = ? AND subject = ? AND class = ? AND stream = ?
                 """)) {
                stmt.setInt(1, teacherId);
                stmt.setString(2, parts[0]);
                stmt.setString(3, parts[1]);
                stmt.setString(4, parts[2]);
                stmt.executeUpdate();

                undoStack.push(new String[]{parts[0], parts[1], parts[2], "DELETE", String.valueOf(teacherId)});
                redoStack.clear();
                loadAssignments(teacherId, listModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error deleting.");
            }
        });

        dialog.setVisible(true);
    }

    private void performUndo() {
        if (undoStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nothing to undo.");
            return;
        }

        String[] action = undoStack.pop();
        redoStack.push(action);

        try (Connection conn = DBConnection.getConnection()) {
            if (action.length == 5 && "DELETE".equals(action[3])) {
                try (PreparedStatement stmt = conn.prepareStatement("""
                    INSERT INTO teacher_subjects (teacher_id, subject, class, stream) VALUES (?, ?, ?, ?)
                """)) {
                    stmt.setInt(1, Integer.parseInt(action[4]));
                    stmt.setString(2, action[0]);
                    stmt.setString(3, action[1]);
                    stmt.setString(4, action[2]);
                    stmt.executeUpdate();
                }
            } else {
                try (PreparedStatement stmt = conn.prepareStatement("""
                    DELETE FROM teacher_subjects WHERE teacher_id = ? AND subject = ? AND class = ? AND stream = ?
                """)) {
                    stmt.setInt(1, Integer.parseInt(action[3]));
                    stmt.setString(2, action[0]);
                    stmt.setString(3, action[1]);
                    stmt.setString(4, action[2]);
                    stmt.executeUpdate();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void performRedo() {
        if (redoStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nothing to redo.");
            return;
        }

        String[] action = redoStack.pop();
        undoStack.push(action);

        try (Connection conn = DBConnection.getConnection()) {
            if (action.length == 5 && "DELETE".equals(action[3])) {
                try (PreparedStatement stmt = conn.prepareStatement("""
                    DELETE FROM teacher_subjects WHERE teacher_id = ? AND subject = ? AND class = ? AND stream = ?
                """)) {
                    stmt.setInt(1, Integer.parseInt(action[4]));
                    stmt.setString(2, action[0]);
                    stmt.setString(3, action[1]);
                    stmt.setString(4, action[2]);
                    stmt.executeUpdate();
                }
            } else {
                try (PreparedStatement stmt = conn.prepareStatement("""
                    INSERT INTO teacher_subjects (teacher_id, subject, class, stream) VALUES (?, ?, ?, ?)
                """)) {
                    stmt.setInt(1, Integer.parseInt(action[3]));
                    stmt.setString(2, action[0]);
                    stmt.setString(3, action[1]);
                    stmt.setString(4, action[2]);
                    stmt.executeUpdate();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadAssignments(int teacherId, DefaultListModel<String> model) {
        model.clear();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("""
                 SELECT subject, class, stream FROM teacher_subjects
                 WHERE teacher_id = ? ORDER BY subject, class, stream
             """)) {
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addElement(rs.getString("subject") + " - " +
                        rs.getString("class") + " - " +
                        rs.getString("stream"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String[] loadDropdown(String table, String column) {
        Vector<String> list = new Vector<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT " + column + " FROM " + table)) {
            while (rs.next()) list.add(rs.getString(column));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load " + table);
        }
        return list.toArray(new String[0]);
    }
}
