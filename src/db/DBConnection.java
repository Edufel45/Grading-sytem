package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.io.File;

public class DBConnection {
    private static final String URL = "jdbc:sqlite:grading.db";

    public static Connection getConnection() {
        try {
            Class.forName("org.sqlite.JDBC"); // Load driver

            // Print absolute path of DB file for debugging
            File f = new File("grading.db");
            System.out.println("Using DB file: " + f.getAbsolutePath());

            Connection conn = DriverManager.getConnection(URL);
            System.out.println("Connected to SQLite DB");
            return conn;
        } catch (Exception e) {
            System.out.println("Error connecting to database");
            e.printStackTrace();
            return null;
        }
    }
}
