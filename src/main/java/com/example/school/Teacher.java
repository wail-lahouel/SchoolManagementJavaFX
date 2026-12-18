package com.example.school;

public class Teacher {
    private String id;
    private String name;
    private String subject;
    private String phone;

    public Teacher(String id, String name, String subject, String phone) {
        this.id = id;
        this.name = name;
        this.subject = subject;
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSubject() { return subject; }
    public String getPhone() { return phone; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setPhone(String phone) { this.phone = phone; }
}
