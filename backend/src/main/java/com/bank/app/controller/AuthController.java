package com.bank.app.controller;

import com.bank.app.dto.ApiResponse;
import com.bank.app.dto.LoginRequest;
import com.bank.app.dto.RegisterRequest;
import com.bank.app.entity.User;
import com.bank.app.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Authentication controller handling user registration and login.
 *
 * <p>Provides REST endpoints for customer registration and JWT-based login.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Constructs a new AuthController with the authentication service.
     *
     * @param authService the authentication service for user operations
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new customer account.
     *
     * <p>Creates a new user with an initial savings account.
     * Returns customer ID, username, and account number upon success.
     *
     * @param req the registration request containing user details
     * @return response containing customer ID, username, and account number
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, String>>> register(@Valid @RequestBody RegisterRequest req) {
        User user = authService.register(req);

        // Safely get account number - account may not be populated in response
        String accountNumber = "";
        if (user.getAccounts() != null && !user.getAccounts().isEmpty()) {
            accountNumber = user.getAccounts().get(0).getAccountNumber();
        }

        Map<String, String> responseData = Map.of(
                "customerId", user.getCustomerId(),
                "username", user.getUsername(),
                "accountNumber", accountNumber
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registration successful. Please note your Customer ID and Account Number for login.", responseData));
    }

    /**
     * Authenticates a user and returns a JWT token.
     *
     * @param req the login request containing username and password
     * @return response containing the JWT token and username
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(@Valid @RequestBody LoginRequest req) {
        String token = authService.login(req);

        Map<String, String> responseData = Map.of(
                "token", token,
                "username", req.getUsername()
        );

        return ResponseEntity.ok(ApiResponse.ok("Login successful", responseData));
    }
}
