package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.*;
import java.awt.*;
import java.io.FileWriter;
import java.sql.*;
import java.util.*;
import java.util.List;

public class ViewStudentSummaryUI extends JFrame {
    private DefaultTableModel model;
    private JTable table;

    // Keep track of rows edited since last save
    private Set<Integer> editedRows = new HashSet<>();

    // Backup data for undo
    private Vector<Vector<Object>> backupData = null;

    public ViewStudentSummaryUI() {
        setTitle("\ud83d\udcda Student Marks Summary");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {"ID", "Admission No", "Student Name", "Class", "Math", "English", "Science", "Kiswahili", "History", "Geography", "CRE", "Total", "Average"};

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // ID, Total, Average not editable
                return column != 0 && column != 11 && column != 12;
            }
        };

        table = new JTable(model);
        table.setAutoCreateRowSorter(true);

        // Set custom editors
        setUpEditors();

        JScrollPane scrollPane = new JScrollPane(table);

        JButton refreshBtn = new JButton("\ud83d\udd04 Refresh");
        JButton addBtn = new JButton("\u2795 Add Student");
        JButton saveBtn = new JButton("\u270f\ufe0f Save Edits");
        JButton undoBtn = new JButton("\u21a9 Undo Last Save");
        JButton deleteBtn = new JButton("\u274c Delete Selected");
        JButton exportBtn = new JButton("\ud83d\udcc4 Export CSV");
        JButton printBtn = new JButton("\ud83d\udda8\ufe0f Print");

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(refreshBtn);
        topPanel.add(addBtn);
        topPanel.add(saveBtn);
        topPanel.add(undoBtn);
        topPanel.add(deleteBtn);
        topPanel.add(exportBtn);
        topPanel.add(printBtn);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refreshBtn.addActionListener(e -> loadData());
        addBtn.addActionListener(e -> addStudentDialog());
        saveBtn.addActionListener(e -> saveEditedRows());
        undoBtn.addActionListener(e -> undoChanges());
        deleteBtn.addActionListener(e -> deleteSelected());
        exportBtn.addActionListener(e -> exportToCSV());
        printBtn.addActionListener(e -> {
            try {
                table.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Printing failed.");
            }
        });

        // Listen for cell edits to track edited rows
        model.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                if (row >= 0) {
                    editedRows.add(row);
                }
            }
        });

        loadData();
        setVisible(true);
    }

    private void setUpEditors() {
        // Class column index = 3
        String[] classes = {"Form 1", "Form 2", "Form 3", "Form 4"};
        JComboBox<String> classCombo = new JComboBox<>(classes);
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(classCombo));

        // For marks columns (4 to 10), use spinner for 0-100
        for (int col = 4; col <= 10; col++) {
            SpinnerNumberModel spinnerModel = new SpinnerNumberModel(0, 0, 100, 1);
            JSpinner spinner = new JSpinner(spinnerModel);
            table.getColumnModel().getColumn(col).setCellEditor(new SpinnerEditor(spinner));
        }
    }

    // Custom Spinner editor for JTable cells
    static class SpinnerEditor extends AbstractCellEditor implements TableCellEditor {
        final JSpinner spinner;

        public SpinnerEditor(JSpinner spinner) {
            this.spinner = spinner;
            ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);
        }

        @Override
        public Object getCellEditorValue() {
            return spinner.getValue();
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            spinner.setValue(value instanceof Number ? value : 0);
            return spinner;
        }
    }

    private void loadData() {
        model.setRowCount(0);
        editedRows.clear();
        backupData = null;

        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT s.id, s.admission_number, s.name, s.student_class, " +
                    "MAX(CASE WHEN m.subject = 'Math' THEN m.score ELSE 0 END) AS Math, " +
                    "MAX(CASE WHEN m.subject = 'English' THEN m.score ELSE 0 END) AS English, " +
                    "MAX(CASE WHEN m.subject = 'Science' THEN m.score ELSE 0 END) AS Science, " +
                    "MAX(CASE WHEN m.subject = 'Kiswahili' THEN m.score ELSE 0 END) AS Kiswahili, " +
                    "MAX(CASE WHEN m.subject = 'History' THEN m.score ELSE 0 END) AS History, " +
                    "MAX(CASE WHEN m.subject = 'Geography' THEN m.score ELSE 0 END) AS Geography, " +
                    "MAX(CASE WHEN m.subject = 'CRE' THEN m.score ELSE 0 END) AS CRE " +
                    "FROM students s LEFT JOIN marks m ON m.student_name = s.name " +
                    "GROUP BY s.id, s.admission_number, s.name, s.student_class";

            ResultSet rs = conn.createStatement().executeQuery(query);

            while (rs.next()) {
                int total = 0;
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("admission_number"));
                row.add(rs.getString("name"));
                row.add(rs.getString("student_class"));

                for (String subject : new String[]{"Math", "English", "Science", "Kiswahili", "History", "Geography", "CRE"}) {
                    int mark = rs.getInt(subject);
                    row.add(mark);
                    total += mark;
                }

                row.add(total);
                row.add(total / 7);
                model.addRow(row);
            }

            // Make backup for undo (deep copy)
            backupData = deepCopyModelData();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load data.");
            e.printStackTrace();
        }
    }

    // Save all edited rows at once (batch update)
    private void saveEditedRows() {
        if (editedRows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No changes to save.");
            return;
        }

        // Confirm save
        int confirm = JOptionPane.showConfirmDialog(this,
                "Save changes for " + editedRows.size() + " row(s)?", "Confirm Save", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            String[] subjects = {"Math", "English", "Science", "Kiswahili", "History", "Geography", "CRE"};

            // Prepare update for students table
            PreparedStatement psStudent = conn.prepareStatement(
                    "UPDATE students SET name = ?, admission_number = ?, student_class = ? WHERE id = ?");

            // Prepare delete marks statement
            PreparedStatement psDeleteMarks = conn.prepareStatement("DELETE FROM marks WHERE student_name = ?");

            // Prepare insert marks statement
            PreparedStatement psInsertMark = conn.prepareStatement(
                    "INSERT INTO marks (student_name, subject, class, stream, exam_type, score) VALUES (?, ?, ?, ?, ?, ?)");

            for (int row : editedRows) {
                int id = (int) model.getValueAt(row, 0);
                String admissionNo = model.getValueAt(row, 1).toString();
                String name = model.getValueAt(row, 2).toString();
                String studentClass = model.getValueAt(row, 3).toString();

                // Validate marks before updating
                for (int i = 0; i < subjects.length; i++) {
                    Object val = model.getValueAt(row, 4 + i);
                    int mark;
                    try {
                        if (val instanceof Number) {
                            mark = ((Number) val).intValue();
                        } else {
                            mark = Integer.parseInt(val.toString());
                        }
                        if (mark < 0 || mark > 100)
                            throw new NumberFormatException("Mark out of range");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Invalid mark for " + subjects[i] +
                                " in row " + (row + 1) + ". Must be 0-100.");
                        conn.rollback();
                        return;
                    }
                }

                // Update student
                psStudent.setString(1, name);
                psStudent.setString(2, admissionNo);
                psStudent.setString(3, studentClass);
                psStudent.setInt(4, id);
                psStudent.addBatch();

                // Delete old marks for student
                psDeleteMarks.setString(1, name);
                psDeleteMarks.addBatch();
            }

            psStudent.executeBatch();
            psDeleteMarks.executeBatch();

            // Insert new marks
            for (int row : editedRows) {
                String name = model.getValueAt(row, 2).toString();
                String studentClass = model.getValueAt(row, 3).toString();

                for (int i = 0; i < subjects.length; i++) {
                    int mark = ((Number) model.getValueAt(row, 4 + i)).intValue();
                    psInsertMark.setString(1, name);
                    psInsertMark.setString(2, subjects[i]);
                    psInsertMark.setString(3, studentClass);
                    psInsertMark.setString(4, "");
                    psInsertMark.setString(5, "main");
                    psInsertMark.setInt(6, mark);
                    psInsertMark.addBatch();
                }
            }
            psInsertMark.executeBatch();

            conn.commit();

            JOptionPane.showMessageDialog(this, "Changes saved successfully.");

            // Update backup for undo
            backupData = deepCopyModelData();

            editedRows.clear();

            loadData();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to save changes.");
        }
    }

    private void undoChanges() {
        if (backupData == null) {
            JOptionPane.showMessageDialog(this, "Nothing to undo.");
            return;
        }

        // Restore backup data
        model.setRowCount(0);
        for (Vector<Object> row : backupData) {
            model.addRow(new Vector<>(row));
        }
        editedRows.clear();
        JOptionPane.showMessageDialog(this, "Undo successful. Last saved changes reverted.");
    }

    private void deleteSelected() {
        int[] selectedRows = table.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Select one or more rows to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the selected " + selectedRows.length + " student(s)?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement psDeleteMarks = conn.prepareStatement("DELETE FROM marks WHERE student_name = ?");
            PreparedStatement psDeleteStudent = conn.prepareStatement("DELETE FROM students WHERE id = ?");

            for (int selRow : selectedRows) {
                int row = table.convertRowIndexToModel(selRow);

                int id = (int) model.getValueAt(row, 0);
                String name = model.getValueAt(row, 2).toString();

                psDeleteMarks.setString(1, name);
                psDeleteMarks.addBatch();

                psDeleteStudent.setInt(1, id);
                psDeleteStudent.addBatch();
            }

            psDeleteMarks.executeBatch();
            psDeleteStudent.executeBatch();

            conn.commit();

            JOptionPane.showMessageDialog(this, "Selected student(s) deleted successfully.");
            loadData();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to delete students.");
        }
    }

    private void addStudentDialog() {
        JTextField nameField = new JTextField();
        JTextField admField = new JTextField();

        String[] classes = {"Form 1", "Form 2", "Form 3", "Form 4"};
        JComboBox<String> classCombo = new JComboBox<>(classes);

        JTextField mathField = new JTextField("0");
        JTextField engField = new JTextField("0");
        JTextField sciField = new JTextField("0");
        JTextField kisField = new JTextField("0");
        JTextField histField = new JTextField("0");
        JTextField geoField = new JTextField("0");
        JTextField creField = new JTextField("0");

        JPanel form = new JPanel(new GridLayout(10, 2, 10, 10));
        form.add(new JLabel("Full Name:")); form.add(nameField);
        form.add(new JLabel("Admission No:")); form.add(admField);
        form.add(new JLabel("Class:")); form.add(classCombo);
        form.add(new JLabel("Math:")); form.add(mathField);
        form.add(new JLabel("English:")); form.add(engField);
        form.add(new JLabel("Science:")); form.add(sciField);
        form.add(new JLabel("Kiswahili:")); form.add(kisField);
        form.add(new JLabel("History:")); form.add(histField);
        form.add(new JLabel("Geography:")); form.add(geoField);
        form.add(new JLabel("CRE:")); form.add(creField);

        int res = JOptionPane.showConfirmDialog(this, form, "\u2795 Add Student with Marks", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO students(name, admission_number, student_class) VALUES (?, ?, ?)");
            ps.setString(1, nameField.getText());
            ps.setString(2, admField.getText());
            ps.setString(3, (String) classCombo.getSelectedItem());
            ps.executeUpdate();

            String[] subjects = {"Math", "English", "Science", "Kiswahili", "History", "Geography", "CRE"};
            String[] marks = {
                    mathField.getText(), engField.getText(), sciField.getText(),
                    kisField.getText(), histField.getText(), geoField.getText(), creField.getText()
            };

            PreparedStatement markStmt = conn.prepareStatement(
                    "INSERT INTO marks (student_name, subject, class, stream, exam_type, score) VALUES (?, ?, ?, ?, ?, ?)");

            for (int i = 0; i < subjects.length; i++) {
                int mark = 0;
                try {
                    mark = Integer.parseInt(marks[i]);
                    if (mark < 0 || mark > 100) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid mark for " + subjects[i] + ". Must be 0-100.");
                    return;
                }
                markStmt.setString(1, nameField.getText());
                markStmt.setString(2, subjects[i]);
                markStmt.setString(3, (String) classCombo.getSelectedItem());
                markStmt.setString(4, "");
                markStmt.setString(5, "main");
                markStmt.setInt(6, mark);
                markStmt.addBatch();
            }
            markStmt.executeBatch();

            JOptionPane.showMessageDialog(this, "Student and marks added!");
            loadData();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding student.");
            ex.printStackTrace();
        }
    }

    private void exportToCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
            for (int i = 0; i < model.getColumnCount(); i++) {
                fw.write(model.getColumnName(i));
                if (i < model.getColumnCount() - 1) fw.write(",");
            }
            fw.write("\n");

            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object val = model.getValueAt(r, c);
                    fw.write((val != null ? val.toString() : "") + (c < model.getColumnCount() - 1 ? "," : ""));
                }
                fw.write("\n");
            }
            JOptionPane.showMessageDialog(this, "CSV exported successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error exporting CSV.");
            ex.printStackTrace();
        }
    }

    // Utility: deep copy model data for undo
    private Vector<Vector<Object>> deepCopyModelData() {
        Vector<Vector<Object>> copy = new Vector<>();
        for (int r = 0; r < model.getRowCount(); r++) {
            Vector<Object> row = new Vector<>();
            for (int c = 0; c < model.getColumnCount(); c++) {
                row.add(model.getValueAt(r, c));
            }
            copy.add(row);
        }
        return copy;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ViewStudentSummaryUI::new);
    }
}  