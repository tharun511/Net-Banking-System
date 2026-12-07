package com.bank.app.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility class for JWT token generation and validation.
 *
 * <p>Creates and verifies JWT tokens using HMAC-SHA256 signing.
 * Tokens contain the username as the subject and expire after the configured duration.
 */
@Component
public class JwtUtil {

    /**
     * Secret key used for signing tokens.
     *
     * <p>In production, load this from an environment variable or secrets manager,
     * never hardcode in source code. JWT_SECRET environment variable recommended
     * with minimum 32 characters.
     */
    @Value("${app.jwt.secret}")
    private String secret;

    /**
     * Token expiration time in milliseconds.
     *
     * <p>Default is 30 minutes, matching typical net-banking session timeout.
     */
    @Value("${app.jwt.expiration-ms:1800000}")
    private long expirationMs;

    /**
     * Creates the SecretKey used for signing and verifying tokens.
     *
     * @return the HMAC-SHA256 key derived from the secret
     */
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a JWT token for the given username.
     *
     * <p>The token contains the username as subject and expires after the configured duration.
     *
     * @param username the username to include in the token payload
     * @return a signed JWT token string
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts the username from a valid JWT token.
     *
     * @param token the JWT token to extract username from
     * @return the username (subject) stored in the token
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Validates whether a JWT token is valid and not expired.
     *
     * <p>Also verifies the token signature and checks for tampering.
     *
     * @param token the JWT token to validate
     * @return true if the token is valid, not expired, and properly signed; false otherwise
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Parses and returns the claims from a JWT token.
     *
     * @param token the JWT token to parse
     * @return the claims contained in the token
     */
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
