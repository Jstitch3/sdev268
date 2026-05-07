package com.abc.payroll.model;

public class User {
    private String passwordHash;
    private String role;
    private String username;

    public User(){}

    public User(String username, String passwordHash, String role) {
        this.passwordHash = passwordHash;
        this.role = role;
        this.username = username;
    }

    public String getPasswordHash() { return this.passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return this.role; }
    public void setRole(String role) { this.role = role; }

    public String getUsername() { return this.username; }
    public void setUsername(String username) { this.username = username; }

}