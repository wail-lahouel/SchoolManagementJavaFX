package com.example.school;

public class Grade {
    private String id;
    private String studentName;
    private String subject;
    private double score;

    public Grade(String id, String studentName, String subject, double score) {
        this.id = id;
        this.studentName = studentName;
        this.subject = subject;
        this.score = score;
    }

    public String getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getSubject() { return subject; }
    public double getScore() { return score; }

    public void setId(String id) { this.id = id; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setScore(double score) { this.score = score; }
}
