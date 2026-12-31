
package com.ecommerce.auth.dto;

public class LoginResponse {
    private String token;
    private String tokenType;
    private String name;
    private String email;
    private String role;

    public LoginResponse(
            String token,
            String tokenType,
            String name,
            String email,
            String role) {

        this.token = token;
        this.tokenType = tokenType;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
}