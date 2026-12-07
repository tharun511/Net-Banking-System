package com.bank.app.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a financial transaction in the system.
 * Records fund transfers, deposits, and other monetary operations.
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 30)
    private String referenceNumber;

    @Column(nullable = false, length = 20)
    private String fromAccount;

    @Column(nullable = false, length = 20)
    private String toAccount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    @Column(nullable = false)
    private String transactionType; // NEFT, IMPS, SELF_TRANSFER, ADD_FUNDS

    @Column(nullable = false)
    private String status; // SUCCESS, FAILED, PENDING

    private String remarks;

    private String beneficiaryName;

    @Column(nullable = false, updatable = false)
    private LocalDateTime transactionDate;

    // JPA Lifecycle Callbacks

    @PrePersist
    protected void onCreate() {
        transactionDate = LocalDateTime.now();
    }

    /** Gets the unique database ID of the transaction. */
    public Long getId() {
        return id;
    }

    /** Sets the unique database ID of the transaction. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Gets the unique transaction reference number (e.g., TXN1234567890123). */
    public String getReferenceNumber() {
        return referenceNumber;
    }

    /** Sets the unique transaction reference number. */
    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    /** Gets the source account number (from which funds are debited). */
    public String getFromAccount() {
        return fromAccount;
    }

    /** Sets the source account number. */
    public void setFromAccount(String fromAccount) {
        this.fromAccount = fromAccount;
    }

    /** Gets the destination account number (to which funds are credited). */
    public String getToAccount() {
        return toAccount;
    }

    /** Sets the destination account number. */
    public void setToAccount(String toAccount) {
        this.toAccount = toAccount;
    }

    /** Gets the transaction amount. */
    public BigDecimal getAmount() {
        return amount;
    }

    /** Sets the transaction amount. */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /** Gets the account balance after this transaction was processed. */
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    /** Sets the account balance after this transaction. */
    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    /** Gets the transaction type (IMPS, NEFT, SELF_TRANSFER, ADD_FUNDS). */
    public String getTransactionType() {
        return transactionType;
    }

    /** Sets the transaction type. */
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    /** Gets the transaction status (SUCCESS, FAILED, PENDING). */
    public String getStatus() {
        return status;
    }

    /** Sets the transaction status. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Gets optional remarks for the transaction. */
    public String getRemarks() {
        return remarks;
    }

    /** Sets optional remarks for the transaction. */
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    /** Gets the name of the beneficiary (for transfer transactions). */
    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    /** Sets the name of the beneficiary. */
    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    /** Gets the transaction date and time. */
    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    /** Sets the transaction date and time. */
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }
}
