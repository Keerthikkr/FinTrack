package com.fintrack.dto;

public class AuthResponse {

    private String message;
    private String email;
    private String token;

    public AuthResponse(String message, String email, String token) {
        this.message = message;
        this.email = email;
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public String getEmail() {
        return email;
    }

    public String getToken() {
        return token;
    }
}