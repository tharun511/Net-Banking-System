package com.bank.app.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Represents the request payload for adding a new beneficiary/payee.
 * A beneficiary is a saved account that can be used for faster transfers.
 */
public class BeneficiaryRequest {

    @NotBlank(message = "Nickname is required")
    private String nickname;

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotBlank(message = "IFSC code is required")
    private String ifscCode;

    private String bankName;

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

    /** Gets the name of the beneficiary's bank (optional). */
    public String getBankName() {
        return bankName;
    }

    /** Sets the name of the beneficiary's bank (optional). */
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
}
