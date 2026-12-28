package com.example.sims;

public class Student {
    private final long databaseId;
    private final String studentId;
    private final String fullName;
    private final String department;
    private final String phoneNumber;

    public Student(long databaseId, String studentId, String fullName, String department, String phoneNumber) {
        this.databaseId = databaseId;
        this.studentId = studentId;
        this.fullName = fullName;
        this.department = department;
        this.phoneNumber = phoneNumber;
    }

    public long getDatabaseId() {
        return databaseId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDepartment() {
        return department;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}

