package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.ForgotPasswordRequestDto;
import com.GroupSix.SingleWallet.dto.ResetPasswordRequestDto;
import com.GroupSix.SingleWallet.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit tests for the forgot-password and reset-password endpoints in AuthController.
// Uses Mockito to mock AuthService — no web server or Spring context is started.
class ForgotPasswordControllerTest {

    private AuthService authService;
    private AuthController authController;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        authController = new AuthController(authService);
    }

    // ─── POST /auth/forgot-password ───────────────────────────────────────────

    // If the service succeeds, the endpoint should return 200 with confirmation message
    @Test
    void forgotPassword_success_returns200() {
        ForgotPasswordRequestDto request = new ForgotPasswordRequestDto();
        request.setEmail("user@example.com");
        doNothing().when(authService).forgotPassword("user@example.com");

        ResponseEntity<String> response = authController.forgotPassword(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Verification code sent", response.getBody());
    }

    // If the service throws a 404 ResponseStatusException (email not found), propagate that status
    @Test
    void forgotPassword_emailNotFound_returns404() {
        ForgotPasswordRequestDto request = new ForgotPasswordRequestDto();
        request.setEmail("nobody@example.com");
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "No account found with that email"))
            .when(authService).forgotPassword("nobody@example.com");

        ResponseEntity<String> response = authController.forgotPassword(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("No account found"));
    }

    // If the service throws a generic Exception, the endpoint should return 500
    @Test
    void forgotPassword_serverError_returns500() {
        ForgotPasswordRequestDto request = new ForgotPasswordRequestDto();
        request.setEmail("user@example.com");
        doThrow(new RuntimeException("Database unreachable"))
            .when(authService).forgotPassword("user@example.com");

        ResponseEntity<String> response = authController.forgotPassword(request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Server error"));
    }

    // ─── POST /auth/reset-password ────────────────────────────────────────────

    // If the service succeeds, the endpoint should return 200 with confirmation message
    @Test
    void resetPassword_success_returns200() {
        ResetPasswordRequestDto request = new ResetPasswordRequestDto();
        request.setToken("123456");
        request.setNewPassword("newSecret!");
        doNothing().when(authService).resetPassword("123456", "newSecret!");

        ResponseEntity<String> response = authController.resetPassword(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Password reset successfully", response.getBody());
    }

    // If the service throws a RuntimeException (bad / expired token), the endpoint should return 400
    @Test
    void resetPassword_invalidToken_returns400() {
        ResetPasswordRequestDto request = new ResetPasswordRequestDto();
        request.setToken("000000");
        request.setNewPassword("anything");
        doThrow(new RuntimeException("Invalid or expired token"))
            .when(authService).resetPassword("000000", "anything");

        ResponseEntity<String> response = authController.resetPassword(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
