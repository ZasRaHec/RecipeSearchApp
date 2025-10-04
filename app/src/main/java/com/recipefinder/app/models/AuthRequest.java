package com.recipefinder.app.models;

public class AuthRequest {
    private String username;
    private String password;
    private String email; // для регистрации

    // Конструктор для логина
    public AuthRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Конструктор для регистрации
    public AuthRequest(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // Getters и Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}