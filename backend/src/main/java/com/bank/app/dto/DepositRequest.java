package com.bank.app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Represents the request payload for adding funds to an account.
 * Simulates a top-up via UPI, debit card, or other external sources.
 */
public class DepositRequest {

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotNull(message = "Deposit amount is required")
    @DecimalMin(value = "1.0", message = "Minimum deposit amount is ₹1.00")
    private BigDecimal amount;

    /** Source of funds: UPI, DEBIT_CARD, NET_BANKING, CASH_DEPOSIT. */
    private String source;

    /** Optional remarks for the deposit transaction. */
    private String remarks;

    /** Gets the account number to receive the deposit. */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** Sets the account number to receive the deposit. */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    /** Gets the deposit amount. Minimum is ₹1.00. */
    public BigDecimal getAmount() {
        return amount;
    }

    /** Sets the deposit amount. */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /** Gets the source of the deposit funds. */
    public String getSource() {
        return source;
    }

    /** Sets the source of the deposit funds. */
    public void setSource(String source) {
        this.source = source;
    }

    /** Gets optional remarks for the deposit transaction. */
    public String getRemarks() {
        return remarks;
    }

    /** Sets optional remarks for the deposit transaction. */
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
