
package com.booking.service_booking.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    private final String secret = "my-test-secret-key-must-be-at-least-32-bytes-long";

    @BeforeEach
    void setUp() {

        jwtService = new JwtService();

        // Inject values normally provided by application.properties
        ReflectionTestUtils.setField(jwtService, "secret", secret);

        // Token validity: 24 hours
        ReflectionTestUtils.setField(jwtService, "expiration", 86400000L);
    }

    // 1. Generate JWT token
    @Test
    void shouldGenerateTokenSuccessfully() {

        String token = jwtService.generateToken("rahul@example.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());

        assertEquals(
                "rahul@example.com",
                jwtService.extractEmail(token));
    }

    // 2. Extract email from token
    @Test
    void shouldExtractEmailSuccessfully() {

        String token = jwtService.generateToken("rahul@example.com");

        String email = jwtService.extractEmail(token);

        assertEquals("rahul@example.com", email);
    }

    // 3. Validate correct token and email
    @Test
    void shouldValidateTokenSuccessfully() {

        String token = jwtService.generateToken("rahul@example.com");

        boolean result = jwtService.isTokenValid(
                token,
                "rahul@example.com");

        assertTrue(result);
    }

    // 4. Reject token when email does not match
    @Test
    void shouldReturnFalseForDifferentEmail() {

        String token = jwtService.generateToken("rahul@example.com");

        boolean result = jwtService.isTokenValid(
                token,
                "arjun@example.com");

        assertFalse(result);
    }

    // 5. Reject expired token
    @Test
    void shouldRejectExpiredToken() {

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());

        String expiredToken = Jwts.builder()
                .subject("rahul@example.com")
                .issuedAt(new Date(System.currentTimeMillis() - 120000))
                .expiration(new Date(System.currentTimeMillis() - 60000))
                .signWith(key)
                .compact();

        assertThrows(
                ExpiredJwtException.class,
                () -> jwtService.extractEmail(expiredToken));
    }
}
