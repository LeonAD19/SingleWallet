package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.config.JwtService;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Unit tests for the forgot-password and reset-password methods in AuthService.
// Uses Mockito to mock all dependencies — no Spring context or database required.
class ForgotPasswordServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private EmailService emailService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        emailService = mock(EmailService.class);
        JwtService jwtService = mock(JwtService.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtService, emailService);
    }

    // ─── forgotPassword ───────────────────────────────────────────────────────

    // Email lookup should normalize input (trim + lowercase) before querying
    @Test
    void forgotPassword_normalizesEmail() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        authService.forgotPassword("  USER@EXAMPLE.COM  ");

        verify(userRepository).findByEmail("user@example.com");
    }

    // A matching user should have their reset token and expiry saved
    @Test
    void forgotPassword_savesResetTokenAndExpiry() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        authService.forgotPassword("user@example.com");

        verify(userRepository).save(user);
        assertNotNull(user.getResetToken());
        assertEquals(6, user.getResetToken().length());
        assertTrue(user.getResetToken().matches("[0-9]{6}"));
        assertNotNull(user.getResetTokenExpiry());
        assertTrue(user.getResetTokenExpiry().isAfter(LocalDateTime.now()));
    }

    // Token expiry should be approximately 5 minutes from now
    @Test
    void forgotPassword_tokenExpiresFiveMinutesFromNow() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        LocalDateTime before = LocalDateTime.now().plusMinutes(4).plusSeconds(55);
        authService.forgotPassword("user@example.com");
        LocalDateTime after = LocalDateTime.now().plusMinutes(5).plusSeconds(5);

        assertTrue(user.getResetTokenExpiry().isAfter(before));
        assertTrue(user.getResetTokenExpiry().isBefore(after));
    }

    // Email service should be called once with the user's email and the generated token
    @Test
    void forgotPassword_sendsEmail() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        authService.forgotPassword("user@example.com");

        verify(emailService).sendPasswordResetEmail(eq("user@example.com"), anyString());
    }

    // If the email is not found, a 404 ResponseStatusException should be thrown
    @Test
    void forgotPassword_emailNotFound_throws404() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> authService.forgotPassword("nobody@example.com")
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("No account found with that email", ex.getReason());
    }

    // If email service throws, the method should not propagate the exception (fire-and-forget)
    @Test
    void forgotPassword_emailFailure_doesNotPropagateException() {
        User user = userWithEmail("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        doThrow(new RuntimeException("SMTP error")).when(emailService)
            .sendPasswordResetEmail(anyString(), anyString());

        // Should complete without throwing
        assertDoesNotThrow(() -> authService.forgotPassword("user@example.com"));
        // Token should still be saved to DB before the email attempt
        verify(userRepository).save(user);
    }

    // ─── resetPassword ────────────────────────────────────────────────────────

    // Valid token with unexpired expiry should update the password and clear the token fields
    @Test
    void resetPassword_validToken_updatesPassword() {
        User user = userWithResetToken("123456", LocalDateTime.now().plusMinutes(4));
        when(userRepository.findByResetToken("123456")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newSecret!")).thenReturn("hashed_newSecret!");

        authService.resetPassword("123456", "newSecret!");

        verify(passwordEncoder).encode("newSecret!");
        verify(userRepository).save(user);
        assertEquals("hashed_newSecret!", user.getPassword());
        assertNull(user.getResetToken());
        assertNull(user.getResetTokenExpiry());
    }

    // A token that does not exist in the database should throw RuntimeException
    @Test
    void resetPassword_invalidToken_throwsException() {
        when(userRepository.findByResetToken(anyString())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
            authService.resetPassword("000000", "newPass")
        );
        verify(userRepository, never()).save(any());
    }

    // A token that exists but whose expiry is in the past should be rejected
    @Test
    void resetPassword_expiredToken_throwsException() {
        User user = userWithResetToken("123456", LocalDateTime.now().minusMinutes(1));
        when(userRepository.findByResetToken("123456")).thenReturn(Optional.of(user));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            authService.resetPassword("123456", "newPass")
        );
        assertTrue(ex.getMessage().contains("expired"));
        verify(userRepository, never()).save(any());
    }

    // A token with a null expiry should also be treated as expired
    @Test
    void resetPassword_nullExpiry_throwsException() {
        User user = userWithResetToken("123456", null);
        when(userRepository.findByResetToken("123456")).thenReturn(Optional.of(user));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            authService.resetPassword("123456", "newPass")
        );
        assertTrue(ex.getMessage().contains("expired"));
    }

    // After a successful reset the token fields must be null so the code cannot be reused
    @Test
    void resetPassword_clearsTokenAfterReset() {
        User user = userWithResetToken("123456", LocalDateTime.now().plusMinutes(4));
        when(userRepository.findByResetToken("123456")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");

        authService.resetPassword("123456", "anyPassword");

        assertNull(user.getResetToken());
        assertNull(user.getResetTokenExpiry());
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

    private User userWithResetToken(String token, LocalDateTime expiry) {
        User user = userWithEmail("user@example.com");
        user.setResetToken(token);
        user.setResetTokenExpiry(expiry);
        return user;
    }
}
