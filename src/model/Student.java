package model;

public class Student {
    private int id;
    private String name;
    private String admissionNumber;
    private String studentClass;

    public Student(String name, String admissionNumber, String studentClass) {
        this.name = name;
        this.admissionNumber = admissionNumber;
        this.studentClass = studentClass;
    }

    public Student(int id, String name, String admissionNumber, String studentClass) {
        this.id = id;
        this.name = name;
        this.admissionNumber = admissionNumber;
        this.studentClass = studentClass;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public String getStudentClass() {
        return studentClass;
    }
}
