package com.GroupSix.SingleWallet.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

// Unit tests for JwtService — tests JWT token generation and validation without Spring context
class JwtServiceTest {

    private JwtService jwtService;

    // Runs before each test — creates a fresh JwtService and injects the secret key manually
    // We use reflection because @Value only works inside Spring, and we're testing without Spring
    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();
        Field secretKeyField = JwtService.class.getDeclaredField("secretKey");
        secretKeyField.setAccessible(true);
        secretKeyField.set(jwtService, "04dad76707b27ba02a381349e51484b79cc422a19eabbeefe34985f1944d537f");
    }

    // Test that generateToken() actually returns a token string and not null or empty
    @Test
    void testGenerateTokenReturnsNonNull() {
        String token = jwtService.generateToken("test@example.com");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // Test that the generated token has valid JWT structure: header.payload.signature
    @Test
    void testTokenHasThreeParts() {
        String token = jwtService.generateToken("test@example.com");
        assertEquals(3, token.split("\\.").length);
    }

    // Test the full round-trip: generate a token for an email, validate it, confirm we get the same email back
    @Test
    void testValidateReturnsCorrectEmail() {
        String token = jwtService.generateToken("user@example.com");
        assertEquals("user@example.com", jwtService.validateToken(token));
    }

    // Test that a completely fake token string is rejected
    @Test
    void testValidateWithInvalidTokenThrows() {
        assertThrows(RuntimeException.class, () -> jwtService.validateToken("not.a.real.token"));
    }

    // Test that modifying the token payload causes validation to fail (signature mismatch)
    @Test
    void testValidateWithTamperedTokenThrows() {
        String token = jwtService.generateToken("user@example.com");
        String[] parts = token.split("\\.");
        parts[1] = parts[1] + "tampered";
        String tampered = parts[0] + "." + parts[1] + "." + parts[2];
        assertThrows(RuntimeException.class, () -> jwtService.validateToken(tampered));
    }

    // Test that an expired token is rejected by building one with an expiration date in the past
    @Test
    void testExpiredTokenThrows() throws Exception {
        String expiredToken = io.jsonwebtoken.Jwts.builder()
            .setSubject("expired@example.com")
            .setIssuedAt(new java.util.Date(System.currentTimeMillis() - 7200000)) // 2 hours ago
            .setExpiration(new java.util.Date(System.currentTimeMillis() - 3600000)) // 1 hour ago
            .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                "04dad76707b27ba02a381349e51484b79cc422a19eabbeefe34985f1944d537f".getBytes()))
            .compact();

    assertThrows(RuntimeException.class, () -> jwtService.validateToken(expiredToken));
    }
}