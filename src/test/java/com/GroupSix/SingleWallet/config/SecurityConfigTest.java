package com.GroupSix.SingleWallet.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

// Unit tests for SecurityConfig — tests that the password encoder bean uses BCrypt correctly
class SecurityConfigTest {

    // Test that passwordEncoder() returns a BCryptPasswordEncoder specifically, not some other encoder
    @Test
    void testPasswordEncoderReturnsBCrypt() {
        SecurityConfig config = new SecurityConfig(mock(JwtFilter.class));
        PasswordEncoder encoder = config.passwordEncoder();
        assertTrue(encoder instanceof BCryptPasswordEncoder);
}

    // Test that BCrypt actually hashes the password — result starts with "$2a$" and isn't the raw password
    @Test
    void testBCryptHashesPassword() {
        SecurityConfig securityConfig = new SecurityConfig(mock(JwtFilter.class));
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        String hashed = encoder.encode("myPassword");
        // BCrypt hashes always start with "$2a$"
        assertTrue(hashed.startsWith("$2a$"));
        // Raw password should not equal the hash
        assertNotEquals("myPassword", hashed);
    }

    // Test that the correct raw password matches its BCrypt hash (login should succeed)
    @Test
    void testBCryptMatchesCorrectPassword() {
        SecurityConfig config = new SecurityConfig(mock(JwtFilter.class));
        PasswordEncoder encoder = config.passwordEncoder();
        String hashed = encoder.encode("testPass123");
        assertTrue(encoder.matches("testPass123", hashed));
    }

    // Test that a wrong password does NOT match the hash (login should fail)
    @Test
    void testBCryptRejectsWrongPassword() {
        SecurityConfig config = new SecurityConfig(mock(JwtFilter.class));
        PasswordEncoder encoder = config.passwordEncoder();
        String hashed = encoder.encode("correctPassword");
        assertFalse(encoder.matches("wrongPassword", hashed));
    }
}
