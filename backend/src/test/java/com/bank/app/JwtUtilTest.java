package com.bank.app.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link JwtUtil}.
 * <p>
 * Covers JWT token generation, username extraction, and token validation
 * including invalid and empty token edge cases.
 */
@ExtendWith(SpringExtension.class)
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private static final String TEST_SECRET = "test-secret-key-for-unit-testing-at-least-32-chars-long";

    /**
     * Initializes a fresh {@link JwtUtil} instance before each test.
     * Uses reflection to set the private secret key and expiration fields
     * since they are not exposed via setters.
     */
    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Use reflection to set the secret field
        try {
            var field = JwtUtil.class.getDeclaredField("secret");
            field.setAccessible(true);
            field.set(jwtUtil, TEST_SECRET);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        try {
            var field = JwtUtil.class.getDeclaredField("expirationMs");
            field.setAccessible(true);
            field.set(jwtUtil, 3600000L); // 1 hour for testing
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that generating a token produces a non-null, non-empty token string.
     */
    @Test
    void generateToken_CreatesValidToken() {
        // Act
        String token = jwtUtil.generateToken("testuser");

        // Assert
        assertNotNull(token);
        assertTrue(token.length() > 10);
    }

    /**
     * Verifies that extracting the username from a generated token returns
     * the same username that was used to generate it.
     */
    @Test
    void extractUsername_ReturnsCorrectUsername() {
        // Arrange
        String token = jwtUtil.generateToken("testuser");

        // Act
        String username = jwtUtil.extractUsername(token);

        // Assert
        assertEquals("testuser", username);
    }

    /**
     * Verifies that a valid generated token is recognized as valid.
     */
    @Test
    void isTokenValid_ReturnsTrueForValidToken() {
        // Arrange
        String token = jwtUtil.generateToken("testuser");

        // Act
        boolean valid = jwtUtil.isTokenValid(token);

        // Assert
        assertTrue(valid);
    }

    /**
     * Verifies that an invalid token string is rejected as invalid.
     */
    @Test
    void isTokenValid_ReturnsFalseForInvalidToken() {
        // Act
        boolean valid = jwtUtil.isTokenValid("invalid-token");

        // Assert
        assertFalse(valid);
    }

    /**
     * Verifies that an empty token string is rejected as invalid.
     */
    @Test
    void isTokenValid_ReturnsFalseForEmptyToken() {
        // Act
        boolean valid = jwtUtil.isTokenValid("");

        // Assert
        assertFalse(valid);
    }
}