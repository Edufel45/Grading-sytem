package db;

import model.Teacher;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class TeacherDAO {
    public static boolean addTeacher(Teacher teacher) {
        String sql = "INSERT INTO teachers(name, staff_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, teacher.getName());
            stmt.setString(2, teacher.getStaffId());

            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Error adding teacher: " + e.getMessage());
            return false;
        }
    }
}
