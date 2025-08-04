package model;

public class Teacher {
    private String name;
    private String staffId;

    public Teacher(String name, String staffId) {
        this.name = name;
        this.staffId = staffId;
    }

    public String getName() { return name; }
    public String getStaffId() { return staffId; }
}
