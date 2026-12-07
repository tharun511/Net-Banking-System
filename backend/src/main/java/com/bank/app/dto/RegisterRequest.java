package com.bank.app.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Represents the request payload for new account registration.
 * Collects all necessary information to create a new customer account.
 */
public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Username is required")
    @Size(min = 5, max = 20, message = "Username must be between 5 and 20 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "\\d{10}", message = "Mobile number must be exactly 10 digits")
    private String mobile;

    private String panNumber;

    @NotNull(message = "Initial deposit amount is required")
    @DecimalMin(value = "0.0", message = "Initial deposit cannot be negative")
    private BigDecimal initialDeposit;

    /**
     * Gets the customer's full name.
     */
    public String getFullName() {
        return fullName;
    }

    /** Sets the customer's full name. */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** Gets the desired username for login. */
    public String getUsername() {
        return username;
    }

    /** Sets the desired username for login. */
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

    /** Gets the customer's email address. */
    public String getEmail() {
        return email;
    }

    /** Sets the customer's email address. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Gets the customer's mobile number. */
    public String getMobile() {
        return mobile;
    }

    /** Sets the customer's mobile number. */
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    /** Gets the PAN (Permanent Account) number, if provided. */
    public String getPanNumber() {
        return panNumber;
    }

    /** Sets the PAN (Permanent Account) number, if provided. */
    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    /** Gets the initial deposit amount for the opening balance. */
    public BigDecimal getInitialDeposit() {
        return initialDeposit;
    }

    /** Sets the initial deposit amount for the opening balance. */
    public void setInitialDeposit(BigDecimal initialDeposit) {
        this.initialDeposit = initialDeposit;
    }
}
