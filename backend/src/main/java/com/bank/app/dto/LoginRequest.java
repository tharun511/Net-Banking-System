package com.bank.app.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Represents the request payload for user authentication.
 * Users enter their username and password to obtain a JWT token.
 */
public class LoginRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    /** Gets the username for authentication. */
    public String getUsername() {
        return username;
    }

    /** Sets the username for authentication. */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Gets the password for authentication. */
    public String getPassword() {
        return password;
    }

    /** Sets the password for authentication. */
    public void setPassword(String password) {
        this.password = password;
    }
}
