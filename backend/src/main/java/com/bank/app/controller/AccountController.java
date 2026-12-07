package com.bank.app.controller;

import com.bank.app.dto.ApiResponse;
import com.bank.app.entity.Account;
import com.bank.app.entity.User;
import com.bank.app.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for account-related operations.
 *
 * <p>Handles profile information retrieval and account listings.
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    /**
     * Constructs a new AccountController with the account service.
     *
     * @param accountService the account service for data operations
     */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Returns the logged-in user's profile information.
     * Includes customer ID, full name, email, and mobile number.
     *
     * @param auth the authenticated user's security context
     * @return response containing user profile data
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> myProfile(Authentication auth) {
        User user = accountService.getUserByUsername(auth.getName());

        Map<String, Object> profile = new HashMap<>();
        profile.put("customerId", user.getCustomerId());
        profile.put("fullName", user.getFullName());
        profile.put("email", user.getEmail());
        profile.put("mobile", user.getMobile());

        return ResponseEntity.ok(ApiResponse.ok("Profile fetched", profile));
    }

    /**
     * Returns all accounts belonging to the logged-in user.
     * Includes account number, IFSC, type, balance, and status.
     *
     * @param auth the authenticated user's security context
     * @return response containing list of account data
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> myAccounts(Authentication auth) {
        List<Account> accounts = accountService.getAccountsForUser(auth.getName());
        List<Map<String, Object>> accountData = new ArrayList<>();

        for (Account account : accounts) {
            Map<String, Object> accountMap = new HashMap<>();
            accountMap.put("accountNumber", account.getAccountNumber());
            accountMap.put("ifscCode", account.getIfscCode());
            accountMap.put("accountType", account.getAccountType());
            accountMap.put("balance", account.getBalance());
            accountMap.put("status", account.getStatus());
            accountData.add(accountMap);
        }

        return ResponseEntity.ok(ApiResponse.ok("Accounts fetched", accountData));
    }
}
