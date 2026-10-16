package com.example.studentattendanceclasssummary;

public class AttendanceRecord {
    //Encapsulation in private fields
    private String studentName;
    private boolean present;
    //Constructor
    public AttendanceRecord(String studentName, boolean present)
    {
        this.studentName = studentName;
        this.present = present;
    }
    //Getters
    public String getStudentName()
    {
        return studentName;
    }
    public boolean isPresent()
    {
        return present;
    }
}
