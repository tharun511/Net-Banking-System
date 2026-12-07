package com.bank.app.service;

import com.bank.app.entity.Account;
import com.bank.app.entity.User;
import com.bank.app.repository.AccountRepository;
import com.bank.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for account-related operations.
 *
 * <p>Handles fetching user details, account information, and ownership verification.
 * Provides security checks to prevent IDOR (Insecure Direct Object Reference) attacks.
 */
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    /**
     * Constructs a new AccountService with required dependencies.
     *
     * @param accountRepository the account repository for data access
     * @param userRepository the user repository for data access
     */
    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username the username to look up
     * @return the user entity
     * @throws IllegalArgumentException if user is not found
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    /**
     * Retrieves all accounts belonging to a specific user.
     *
     * @param username the username whose accounts to fetch
     * @return list of accounts for the user
     */
    public List<Account> getAccountsForUser(String username) {
        User user = getUserByUsername(username);
        return accountRepository.findByUserId(user.getId());
    }

    /**
     * Retrieves a specific account by its account number.
     *
     * @param accountNumber the account number to look up
     * @return the account entity
     * @throws IllegalArgumentException if account is not found
     */
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
    }

    /**
     * Verifies that the given account number belongs to the authenticated user.
     *
     * <p>This prevents IDOR (Insecure Direct Object Reference) attacks by
     * ensuring users can only access their own accounts.
     *
     * @param username the authenticated user's username
     * @param accountNumber the account number to verify ownership of
     * @throws SecurityException if the account does not belong to the user
     */
    public void verifyOwnership(String username, String accountNumber) {
        User user = getUserByUsername(username);
        Account account = getAccountByNumber(accountNumber);

        if (!account.getUser().getId().equals(user.getId())) {
            throw new SecurityException("This account does not belong to the logged-in user");
        }
    }

    /**
     * Checks if an account belongs to a specific user.
     *
     * <p>Used for preventing self-beneficiary additions.
     *
     * @param username the username to check
     * @param accountNumber the account number to verify
     * @return true if the account belongs to the user, false otherwise
     */
    public boolean isOwnerOfAccount(String username, String accountNumber) {
        User user = getUserByUsername(username);
        Account account = accountRepository.findByAccountNumber(accountNumber).orElse(null);
        return account != null && account.getUser().getId().equals(user.getId());
    }

    /**
     * Checks if an account exists in the system (regardless of ownership).
     *
     * <p>Used for validating beneficiary account numbers.
     *
     * @param accountNumber the account number to check
     * @return true if the account exists, false otherwise
     */
    public boolean accountExists(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber).isPresent();
    }
}
