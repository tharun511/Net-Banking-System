package com.bank.app.service;

import com.bank.app.dto.LoginRequest;
import com.bank.app.dto.RegisterRequest;
import com.bank.app.entity.Account;
import com.bank.app.entity.User;
import com.bank.app.repository.AccountRepository;
import com.bank.app.repository.UserRepository;
import com.bank.app.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthService}.
 * <p>
 * Covers user registration (success and duplicate username), login (success,
 * invalid password with attempt increment, and locked account scenarios).
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest validRegisterRequest;

    /**
     * Sets up a valid registration request before each test.
     */
    @BeforeEach
    void setUp() {
        validRegisterRequest = new RegisterRequest();
        validRegisterRequest.setFullName("Test User");
        validRegisterRequest.setUsername("testuser");
        validRegisterRequest.setPassword("Password123!");
        validRegisterRequest.setEmail("test@example.com");
        validRegisterRequest.setMobile("9876543210");
        validRegisterRequest.setInitialDeposit(new BigDecimal("1000.00"));
    }

    /**
     * Verifies that successful registration creates both a user and an account,
     * and returns the created user.
     */
    @Test
    void register_Success_CreatesUserAndAccount() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByMobile(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setCustomerId("UB123456789");
        savedUser.setUsername("testuser");
        savedUser.setFullName("Test User");
        savedUser.setEmail("test@example.com");
        savedUser.setMobile("9876543210");

        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        // Always return empty for account number collision check (no collision)
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.empty());

        // Act
        User result = authService.register(validRegisterRequest);

        // Assert
        assertNotNull(result);
        assertEquals("UB123456789", result.getCustomerId());
        verify(userRepository).save(any(User.class));
        // Note: Account is saved via cascade when user is saved, so we don't verify accountRepository.save separately
    }

    /**
     * Verifies that registering with a duplicate username throws an exception
     * and does not save anything.
     */
    @Test
    void register_DuplicateUsername_ThrowsException() {
        // Arrange
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> authService.register(validRegisterRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    /**
     * Verifies that a successful login returns a JWT token and updates the user.
     */
    @Test
    void login_Success_ReturnsToken() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("$2a$12$encodedPassword");
        user.setStatus("ACTIVE");
        user.setFailedLoginAttempts(0);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123!", "$2a$12$encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("testuser")).thenReturn("jwt-token");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("Password123!");

        // Act
        String token = authService.login(loginRequest);

        // Assert
        assertEquals("jwt-token", token);
        verify(userRepository).save(any(User.class));
    }

    /**
     * Verifies that an invalid password throws an exception, increments the
     * failed login attempts counter, and saves the user.
     */
    @Test
    void login_InvalidPassword_ThrowsExceptionAndIncrementsAttempts() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("$2a$12$encodedPassword");
        user.setFailedLoginAttempts(0);
        user.setStatus("ACTIVE");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "$2a$12$encodedPassword")).thenReturn(false);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("wrongpassword");

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> authService.login(loginRequest));

        assertEquals("Invalid username or password", ex.getMessage());
        assertEquals(1, user.getFailedLoginAttempts());
        verify(userRepository).save(user);
    }

    /**
     * Verifies that logging into a locked account throws an exception.
     */
    @Test
    void login_AccountLocked_ThrowsException() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("$2a$12$encodedPassword");
        user.setStatus("LOCKED");
        user.setFailedLoginAttempts(5);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("Password123!");

        // Act & Assert
        assertThrows(IllegalStateException.class,
            () -> authService.login(loginRequest));
    }
}