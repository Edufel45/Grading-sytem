package utils;

import db.DBConnection;
import java.sql.Connection;
import java.sql.Statement;

public class DBSetup {
    public static void init() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Create users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL
                );
            """);
            System.out.println("Users table ready");

            // Insert default users
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO users (username, password, role)
                VALUES 
                    ('admin', 'admin123', 'admin'),
                    ('teacher1', 'teach123', 'teacher'),
                    ('student1', 'stud123', 'student');
            """);
            System.out.println("Default users inserted");

            // Create marks table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS marks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_name TEXT NOT NULL,
                    subject TEXT NOT NULL,
                    class TEXT NOT NULL,
                    stream TEXT NOT NULL,
                    exam_type TEXT NOT NULL,
                    score INTEGER NOT NULL
                );
            """);
            System.out.println("Marks table ready");

            // Create students table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS students (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    admission_number TEXT NOT NULL UNIQUE,
                    student_class TEXT NOT NULL
                );
            """);
            System.out.println("Students table ready");

            // Create teachers table (without subject)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS teachers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    staff_id TEXT NOT NULL UNIQUE
                );
            """);
            System.out.println("Teachers table ready");

            // Create teacher-subject-class-stream assignment table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS teacher_subjects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    teacher_id INTEGER NOT NULL,
                    subject TEXT NOT NULL,
                    class TEXT NOT NULL,
                    stream TEXT NOT NULL,
                    FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE,
                    UNIQUE (teacher_id, subject, class, stream)
                );
            """);
            System.out.println("Teacher-subject assignments table ready");

            // Create subjects table (for dropdown)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS subjects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                );
            """);
            System.out.println("Subjects table ready");

            // Create classes table (for dropdown)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS classes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                );
            """);
            System.out.println("Classes table ready");

            // Create streams table (for dropdown)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS streams (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                );
            """);
            System.out.println("Streams table ready");

            // Insert sample subjects if not exists
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO subjects (name) VALUES 
                ('Math'),
                ('English'),
                ('Science'),
                ('Kiswahili'),
                ('History'),
                ('Geography'),
                ('CRE');
            """);
            System.out.println("Sample subjects inserted");

            // Insert sample classes if not exists
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO classes (name) VALUES
                ('Form1'),
                ('Form2'),
                ('Form3'),
                ('Form4');
            """);
            System.out.println("Sample classes inserted");

            // Insert sample streams if not exists
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO streams (name) VALUES
                ('North'),
                ('East'),
                ('West'),
                ('South');
            """);
            System.out.println("Sample streams inserted");

        } catch (Exception e) {
            System.out.println("Error setting up DB");
            e.printStackTrace();
        }
    }
}
