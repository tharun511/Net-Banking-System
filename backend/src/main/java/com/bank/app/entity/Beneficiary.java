package com.bank.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Represents a saved beneficiary/payee that a user can transfer funds to.
 * Beneficiaries allow for faster transfers by storing recipient details.
 */
@Entity
@Table(name = "beneficiaries", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "account_number"}))
public class Beneficiary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nickname;

    @Column(nullable = false, length = 20)
    private String accountNumber;

    @Column(nullable = false, length = 11)
    private String ifscCode;

    @Column(nullable = false)
    private String bankName = "Tharun Net Banking";

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime addedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    // JPA Lifecycle Callbacks

    @PrePersist
    protected void onCreate() {
        addedAt = LocalDateTime.now();
    }

    /** Gets the unique database ID of the beneficiary. */
    public Long getId() {
        return id;
    }

    /** Sets the unique database ID of the beneficiary. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Gets the display name/nickname for the beneficiary. */
    public String getNickname() {
        return nickname;
    }

    /** Sets the display name/nickname for the beneficiary. */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /** Gets the beneficiary's bank account number. */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** Sets the beneficiary's bank account number. */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    /** Gets the IFSC code of the beneficiary's bank branch. */
    public String getIfscCode() {
        return ifscCode;
    }

    /** Sets the IFSC code of the beneficiary's bank branch. */
    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    /** Gets the name of the beneficiary's bank. */
    public String getBankName() {
        return bankName;
    }

    /** Sets the name of the beneficiary's bank. */
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    /** Gets the beneficiary status (ACTIVE, INACTIVE). */
    public String getStatus() {
        return status;
    }

    /** Sets the beneficiary status. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Gets the timestamp when the beneficiary was added. */
    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    /** Sets the timestamp when the beneficiary was added. */
    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    /** Gets the user who owns this beneficiary. */
    public User getUser() {
        return user;
    }

    /** Sets the user who owns this beneficiary. */
    public void setUser(User user) {
        this.user = user;
    }
}
