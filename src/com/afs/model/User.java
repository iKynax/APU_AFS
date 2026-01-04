package com.afs.model;

public abstract class User {
    protected String id;
    protected String username;
    protected String password;
    protected String name;
    protected String gender;
    protected String email;
    protected String phone;
    protected int age;
    protected String role;

    public User(String id, String username, String password, String name, String gender, String email, String phone, int age, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.gender = gender;
        this.email = email;
        this.phone = phone;
        this.age = age;
        this.role = role;
    }

    // Getters
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getAge() { return age; }
    public String getRole() { return role; }

    // Abstract method for CSV
    @Override
    public abstract String toString();
}