package com.bank.app.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a bank account belonging to a user.
 * Each user can have multiple accounts (e.g., savings, current).
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String accountNumber;

    @Column(nullable = false, length = 11)
    private String ifscCode = "TNBN0800001";

    @Column(nullable = false)
    private String accountType = "SAVINGS";

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime openedAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // JPA Lifecycle Callbacks

    @PrePersist
    protected void onCreate() {
        openedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /** Gets the unique database ID of the account. */
    public Long getId() {
        return id;
    }

    /** Sets the unique database ID of the account. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Gets the unique account number (15 digits). */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** Sets the unique account number. */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    /** Gets the IFSC code of the bank branch. */
    public String getIfscCode() {
        return ifscCode;
    }

    /** Sets the IFSC code of the bank branch. */
    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    /** Gets the account type (SAVINGS, CURRENT, etc.). */
    public String getAccountType() {
        return accountType;
    }

    /** Sets the account type. */
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    /** Gets the current account balance. */
    public BigDecimal getBalance() {
        return balance;
    }

    /** Sets the current account balance. */
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    /** Gets the account status (ACTIVE, INACTIVE, FROZEN). */
    public String getStatus() {
        return status;
    }

    /** Sets the account status. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Gets the account opening timestamp. */
    public LocalDateTime getOpenedAt() {
        return openedAt;
    }

    /** Sets the account opening timestamp. */
    public void setOpenedAt(LocalDateTime openedAt) {
        this.openedAt = openedAt;
    }

    /** Gets the last update timestamp. */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** Sets the last update timestamp. */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** Gets the owner of this account. */
    public User getUser() {
        return user;
    }

    /** Sets the owner of this account. */
    public void setUser(User user) {
        this.user = user;
    }
}
