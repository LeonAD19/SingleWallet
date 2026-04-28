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
        assertEquals("If an account exists with that email, your username has been sent.", response.getBody());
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

    // The response body must use the exact ambiguous wording to avoid email enumeration
    @Test
    void forgotUsername_responseBodyIsAmbiguous() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("anyone@example.com");

        ResponseEntity<String> response = authController.forgotUsername(request);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("If an account exists"));
    }

    // Even if the service silently ignores an unknown email, the controller still returns 200
    // (the service uses ifPresent internally, so it never throws for missing emails)
    @Test
    void forgotUsername_unknownEmail_stillReturns200() {
        ForgotUsernameRequestDto request = new ForgotUsernameRequestDto();
        request.setEmail("nobody@example.com");
        // Service does nothing for unknown emails — no exception
        doNothing().when(authService).forgotUsername("nobody@example.com");

        ResponseEntity<String> response = authController.forgotUsername(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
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
