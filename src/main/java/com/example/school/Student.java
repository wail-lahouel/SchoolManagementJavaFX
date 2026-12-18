package com.example.school;

public class Student {
    private String id;
    private String name;
    private int age;
    private String className;
    private String email;

    public Student(String id, String name, int age, String className, String email) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.className = className;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getClassName() { return className; }
    public String getEmail() { return email; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setClassName(String className) { this.className = className; }
    public void setEmail(String email) { this.email = email; }
}
