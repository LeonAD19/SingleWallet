package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.config.JwtService;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Unit tests for the forgotUsername method in AuthService.
// Uses Mockito to mock all dependencies — no Spring context or database required.
class ForgotUsernameServiceTest {

    private UserRepository userRepository;
    private EmailService emailService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        emailService = mock(EmailService.class);
        JwtService jwtService = mock(JwtService.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtService, emailService);
    }

    // Email lookup should normalize input (trim + lowercase) before querying
    @Test
    void forgotUsername_normalizesEmail() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));

        authService.forgotUsername("  USER@EXAMPLE.COM  ");

        verify(userRepository).findByEmailIgnoreCase("user@example.com");
    }

    // When a matching account is found, email service should be called with the correct username
    @Test
    void forgotUsername_sendsUsernameEmail() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));

        authService.forgotUsername("user@example.com");

        verify(emailService).sendUsernameEmail("user@example.com", "testuser");
    }

    // If the email is not found, a 404 ResponseStatusException should be thrown
    @Test
    void forgotUsername_emailNotFound_throws404() {
        when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());

        org.springframework.web.server.ResponseStatusException ex = assertThrows(
            org.springframework.web.server.ResponseStatusException.class,
            () -> authService.forgotUsername("nobody@example.com")
        );
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(emailService, never()).sendUsernameEmail(anyString(), anyString());
    }

    // If email service throws, the exception should not propagate (fire-and-forget)
    @Test
    void forgotUsername_emailFailure_doesNotPropagateException() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
        doThrow(new RuntimeException("SMTP error")).when(emailService)
            .sendUsernameEmail(anyString(), anyString());

        assertDoesNotThrow(() -> authService.forgotUsername("user@example.com"));
    }

    // The email service should be called exactly once per request when user exists
    @Test
    void forgotUsername_sendsExactlyOneEmail() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));

        authService.forgotUsername("user@example.com");

        verify(emailService, times(1)).sendUsernameEmail(anyString(), anyString());
    }

    // Email service should receive both the user's email address and their username
    @Test
    void forgotUsername_sendsCorrectEmailAndUsername() {
        User user = userWithEmail("alice@example.com");
        user.setUsername("alice");
        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.of(user));

        authService.forgotUsername("alice@example.com");

        verify(emailService).sendUsernameEmail("alice@example.com", "alice");
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private User userWithEmail(String email) {
        User user = new User();
        user.setUsername("testuser");
        user.setFullName("Test User");
        user.setEmail(email);
        user.setPassword("hashed_password");
        return user;
    }
}
