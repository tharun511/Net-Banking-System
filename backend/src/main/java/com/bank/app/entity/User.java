package com.bank.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a bank customer user with authentication credentials
 * and personal information. Used for login and account association.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique customer ID displayed to users, e.g., TBN2026000123 */
    @Column(unique = true, nullable = false, length = 20)
    private String customerId;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    @JsonIgnore
    private String password; // Stored as BCrypt hash

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false, length = 10)
    private String mobile;

    private String panNumber;

    @Column(nullable = false)
    private String role = "CUSTOMER";

    @Column(nullable = false)
    private String status = "ACTIVE";

    private int failedLoginAttempts = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Account> accounts = new ArrayList<>();

    // JPA Lifecycle Callbacks

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /** Gets the unique database ID of the user. */
    public Long getId() {
        return id;
    }

    /** Sets the unique database ID of the user. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Gets the unique customer ID displayed to users (e.g., UB2026000123). */
    public String getCustomerId() {
        return customerId;
    }

    /** Sets the unique customer ID displayed to users. */
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    /** Gets the username used for login. */
    public String getUsername() {
        return username;
    }

    /** Sets the username used for login. */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Gets the BCrypt-hashed password. */
    public String getPassword() {
        return password;
    }

    /** Sets the BCrypt-hashed password. */
    public void setPassword(String password) {
        this.password = password;
    }

    /** Gets the customer's full legal name. */
    public String getFullName() {
        return fullName;
    }

    /** Sets the customer's full legal name. */
    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    /** Gets the PAN (Permanent Account Number), if available. */
    public String getPanNumber() {
        return panNumber;
    }

    /** Sets the PAN (Permanent Account Number), if available. */
    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    /** Gets the user's role (e.g., CUSTOMER, ADMIN). */
    public String getRole() {
        return role;
    }

    /** Sets the user's role. */
    public void setRole(String role) {
        this.role = role;
    }

    /** Gets the account status (ACTIVE, LOCKED, etc.). */
    public String getStatus() {
        return status;
    }

    /** Sets the account status. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Gets the count of failed login attempts. */
    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    /** Sets the count of failed login attempts. */
    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    /** Gets the account creation timestamp. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Sets the account creation timestamp. */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** Gets the last update timestamp. */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** Sets the last update timestamp. */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** Gets the list of bank accounts associated with this user. */
    public List<Account> getAccounts() {
        return accounts;
    }

    /** Sets the list of bank accounts associated with this user. */
    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }
}
