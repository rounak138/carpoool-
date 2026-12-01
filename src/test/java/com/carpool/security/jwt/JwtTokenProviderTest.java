package com.carpool.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;
    private final String secret = "9a3f2c4e6b8a1d0f5e7c3b9a2d4e6f8a0b1c2d3e4f5a6b7c8d9e0f1a2b3c4d5e";
    private final long expirationMs = 3600000; // 1 hour

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(secret, expirationMs);
    }

    @Test
    @DisplayName("Should generate valid JWT token with subject and claims")
    void shouldGenerateValidToken() {
        String token = tokenProvider.generateToken("driver.rohan@example.com", 101L);

        assertNotNull(token);
        assertTrue(tokenProvider.validateToken(token));
        assertEquals("driver.rohan@example.com", tokenProvider.getEmailFromToken(token));
        assertEquals(101L, tokenProvider.getUserIdFromToken(token));
    }

    @Test
    @DisplayName("Should reject invalid or tampered JWT token")
    void shouldRejectTamperedToken() {
        String token = tokenProvider.generateToken("rider.amit@example.com", 102L);
        String tamperedToken = token + "xyz";

        assertFalse(tokenProvider.validateToken(tamperedToken));
    }

    @Test
    @DisplayName("Should reject malformed JWT token string")
    void shouldRejectMalformedToken() {
        assertFalse(tokenProvider.validateToken("not-a-valid-token"));
    }
}

