package com.bank.app.service;

import com.bank.app.dto.LoginRequest;
import com.bank.app.dto.RegisterRequest;
import com.bank.app.entity.Account;
import com.bank.app.entity.User;
import com.bank.app.repository.AccountRepository;
import com.bank.app.repository.UserRepository;
import com.bank.app.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Service for user authentication and registration.
 *
 * <p>Handles user registration, login with JWT token generation,
 * and account lockout after multiple failed login attempts.
 */
@Service
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final Random random = new SecureRandom();

    /**
     * Constructs a new AuthService with required dependencies.
     *
     * @param userRepository the user repository for data access
     * @param accountRepository the account repository for data access
     * @param passwordEncoder the BCrypt password encoder for hashing
     * @param jwtUtil the JWT utility for token generation
     */
    public AuthService(UserRepository userRepository, AccountRepository accountRepository,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Registers a new customer account with the provided details.
     *
     * <p>Creates both a user record and an initial savings account.
     * Performs validation to ensure username, email, and mobile number
     * are not already in use.
     *
     * @param req the registration request containing user details
     * @return the newly created user with generated customer ID
     * @throws IllegalArgumentException if username, email, or mobile is already taken
     */
    @Transactional
    public User register(RegisterRequest req) {
        validateUsernameAvailable(req.getUsername());
        validateEmailAvailable(req.getEmail());
        validateMobileAvailable(req.getMobile());

        User user = buildUserFromRequest(req);
        Account initialAccount = createInitialAccount(user, req.getInitialDeposit());

        user.setAccounts(new ArrayList<>(List.of(initialAccount)));
        return userRepository.save(user);
    }

    /**
     * Authenticates a user with their credentials.
     *
     * <p>Implements account lockout after 5 failed attempts.
     * On successful login, failed attempts counter is reset and a JWT token is returned.
     *
     * @param req the login request containing username and password
     * @return a JWT token for the authenticated session
     * @throws IllegalArgumentException if credentials are invalid
     * @throws IllegalStateException if the account is locked
     */
    @Transactional
    public String login(LoginRequest req) {
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if ("LOCKED".equals(user.getStatus())) {
            throw new IllegalStateException(
                "Account is locked due to multiple failed login attempts. " +
                "Please contact customer care.");
        }

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            incrementFailedAttempts(user);
            throw new IllegalArgumentException("Invalid username or password");
        }

        resetFailedAttempts(user);
        return jwtUtil.generateToken(user.getUsername());
    }

    /**
     * Generates a unique customer ID in the format TBNXXXXXXX.
     *
     * @return a unique 11-character customer ID
     */
    private String generateCustomerId() {
        return "TBN" + (100000000 + random.nextInt(900000000));
    }

    /**
     * Generates a unique 15-digit account number.
     * Recursively generates if there's an unlikely collision.
     *
     * @return a unique 15-digit account number
     */
    private String generateAccountNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            sb.append(random.nextInt(10));
        }
        String accNum = sb.toString();

        if (accountRepository.findByAccountNumber(accNum).isPresent()) {
            return generateAccountNumber();
        }
        return accNum;
    }

    // Helper methods for better readability

    private void validateUsernameAvailable(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken");
        }
    }

    private void validateEmailAvailable(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }
    }

    private void validateMobileAvailable(String mobile) {
        if (userRepository.existsByMobile(mobile)) {
            throw new IllegalArgumentException("Mobile number is already registered");
        }
    }

    private User buildUserFromRequest(RegisterRequest req) {
        User user = new User();
        user.setCustomerId(generateCustomerId());
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setMobile(req.getMobile());
        user.setPanNumber(req.getPanNumber());
        return user;
    }

    private Account createInitialAccount(User user, java.math.BigDecimal initialDeposit) {
        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setUser(user);
        account.setBalance(initialDeposit != null ? initialDeposit : java.math.BigDecimal.ZERO);
        return account;
    }

    private void incrementFailedAttempts(User user) {
        user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
        if (user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS) {
            user.setStatus("LOCKED");
        }
        userRepository.save(user);
    }

    private void resetFailedAttempts(User user) {
        user.setFailedLoginAttempts(0);
        userRepository.save(user);
    }
}
