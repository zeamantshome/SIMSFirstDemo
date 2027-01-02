
package com.example.sims;

public class Grade {

    private final long databaseId;
    private final long studentDatabaseId;

    private final String studentId;
    private final String studentName;
    private final String subject;

    private final double score;
    private final double maximumScore;

    private final String status;

    public Grade(
            long databaseId,
            long studentDatabaseId,
            String studentId,
            String studentName,
            String subject,
            double score,
            double maximumScore,
            String status) {

        this.databaseId = databaseId;
        this.studentDatabaseId = studentDatabaseId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.score = score;
        this.maximumScore = maximumScore;
        this.status = status;
    }

    public long getDatabaseId() {
        return databaseId;
    }

    public long getStudentDatabaseId() {
        return studentDatabaseId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getSubject() {
        return subject;
    }

    public double getScore() {
        return score;
    }

    public double getMaximumScore() {
        return maximumScore;
    }

    public String getStatus() {
        return status;
    }
}
