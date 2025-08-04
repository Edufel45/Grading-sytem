import db.DBConnection;
import java.sql.*;

public class LoginTest {
    public static void main(String[] args) throws Exception {
        String[] testUsers = {"admin", "teacher1", "student1"};
        String[] testPasses = {"admin123", "teach123", "stud123"};

        try (Connection conn = DBConnection.getConnection()) {
            for (int i = 0; i < testUsers.length; i++) {
                String user = testUsers[i];
                String pass = testPasses[i];

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM users WHERE username = ? AND password = ?")) {
                    ps.setString(1, user);
                    ps.setString(2, pass);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        System.out.println("Login SUCCESS for user: " + user + " | Role: " + rs.getString("role"));
                    } else {
                        System.out.println("Login FAILED for user: " + user);
                    }
                    rs.close();
                }
            }
        }
    }
}
