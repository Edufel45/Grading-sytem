import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import db.DBConnection;

public class CheckUsers {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            System.out.println("\n📋 Current Users in Database:");
            while (rs.next()) {
                System.out.println(" - " + rs.getString("username") +
                        " | " + rs.getString("password") +
                        " | " + rs.getString("role"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


