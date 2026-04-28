package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.ForgotUsernameRequestDto;
import com.GroupSix.SingleWallet.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit tests for the forgot-username endpoint in AuthController.
// Uses Mockito to mock AuthService — no web server or Spring context is started.
class ForgotUsernameControllerTest {

    private AuthService authService;
    private AuthController authController;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        authController = new AuthController(authService);
    }

    // ─── POST /api/auth/forgot-username ──────────────────────────────────────

    // When the service completes normally, the endpoint should return 200 with the
    // standard ambiguous confirmation message (does not reveal whether the email exists)
    @Test
    void forgotUsername_success_returns200() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("user@example.com");
        doNothing().when(authService).forgotUsername("user@example.com");

        ResponseEntity<String> response = authController.forgotUsername(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Your username has been sent to your email address.", response.getBody());
    }

    // The controller must delegate to authService.forgotUsername with the email from the request body
    @Test
    void forgotUsername_delegatesToService() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("user@example.com");

        authController.forgotUsername(request);

        verify(authService, times(1)).forgotUsername("user@example.com");
    }

    // The controller should call the service with exactly the email supplied in the request
    @Test
    void forgotUsername_passesEmailToService() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("alice@domain.org");

        authController.forgotUsername(request);

        verify(authService).forgotUsername("alice@domain.org");
    }

    // The response body should confirm the email was sent
    @Test
    void forgotUsername_responseBodyConfirmsSent() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("anyone@example.com");

        ResponseEntity<String> response = authController.forgotUsername(request);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("sent"));
    }

    // When the service throws 404 (email not found), the controller should return 404
    @Test
    void forgotUsername_unknownEmail_returns404() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("nobody@example.com");
        doThrow(new org.springframework.web.server.ResponseStatusException(
            HttpStatus.NOT_FOUND, "No account found with that email address."))
            .when(authService).forgotUsername("nobody@example.com");

        ResponseEntity<String> response = authController.forgotUsername(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("No account found"));
    }

    // If the service throws an unexpected runtime exception the controller should propagate it
    @Test
    void forgotUsername_serviceThrows_propagatesException() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("user@example.com");
        doThrow(new RuntimeException("Unexpected failure"))
            .when(authService).forgotUsername("user@example.com");

        assertThrows(RuntimeException.class, () -> authController.forgotUsername(request));
    }
}
