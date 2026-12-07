package com.bank.app.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Represents the request payload for a fund transfer.
 * Supports different transfer types: IMPS (instant), NEFT (batch), and self-transfer.
 */
public class TransferRequest {

    @NotBlank(message = "Source account number is required")
    private String fromAccount;

    @NotBlank(message = "Destination account number is required")
    private String toAccount;

    @NotNull(message = "Transfer amount is required")
    @DecimalMin(value = "1.0", message = "Minimum transfer amount is ₹1.00")
    private BigDecimal amount;

    @NotBlank(message = "Transaction type is required")
    private String transactionType; // IMPS, NEFT, or SELF_TRANSFER

    private String remarks;

    private String beneficiaryName;

    /** Transaction PIN (MPIN) for verifying the transfer. */
    @NotBlank(message = "Transaction PIN (MPIN) is required")
    private String mpin;

    /** Gets the source account number from which funds are debited. */
    public String getFromAccount() {
        return fromAccount;
    }

    /** Sets the source account number. */
    public void setFromAccount(String fromAccount) {
        this.fromAccount = fromAccount;
    }

    /** Gets the destination account number to which funds are credited. */
    public String getToAccount() {
        return toAccount;
    }

    /** Sets the destination account number. */
    public void setToAccount(String toAccount) {
        this.toAccount = toAccount;
    }

    /** Gets the transfer amount. Minimum is ₹1.00. */
    public BigDecimal getAmount() {
        return amount;
    }

    /** Sets the transfer amount. */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /** Gets the transfer type (IMPS, NEFT, or SELF_TRANSFER). */
    public String getTransactionType() {
        return transactionType;
    }

    /** Sets the transfer type. */
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    /** Gets optional remarks for the transaction. */
    public String getRemarks() {
        return remarks;
    }

    /** Sets optional remarks for the transaction. */
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    /** Gets the name of the beneficiary for reference. */
    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    /** Sets the name of the beneficiary. */
    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    /** Gets the transaction PIN for authorization. */
    public String getMpin() {
        return mpin;
    }

    /** Sets the transaction PIN for authorization. */
    public void setMpin(String mpin) {
        this.mpin = mpin;
    }
}
