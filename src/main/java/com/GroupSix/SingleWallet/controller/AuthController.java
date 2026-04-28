/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: This class is the controller for authentication-related endpoints.
    It handles user registration and login requests, delegating the actual logic to the AuthService.
    The controller defines two endpoints: /auth/register for user registration and /auth/login for user login,
    both of which accept JSON payloads and return appropriate responses.
 */

package com.GroupSix.SingleWallet.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.GroupSix.SingleWallet.dto.LoginRequestDto;
import com.GroupSix.SingleWallet.dto.RegisterRequestDto;
import com.GroupSix.SingleWallet.dto.ForgotPasswordRequestDto;
import com.GroupSix.SingleWallet.dto.ResetPasswordRequestDto;
import com.GroupSix.SingleWallet.dto.ForgotUsernameRequestDto;
import com.GroupSix.SingleWallet.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// @RestController: Tells spring to treat this class as a REST controller, which means it will handle HTTP requests and return JSON responses
// @RequestMapping("/api/auth"): All endpoints in this controller will be prefixed with /api/auth, so the full paths will be /api/auth/register and /api/auth/login
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthService authService; // AuthService is injected into the controller to handle authentication operations

    // Constructor for AuthController that takes an AuthService as a parameter, allowing Spring to inject the service when creating the controller
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register") // Handles POST requests to /api/auth/register for user registration
    public ResponseEntity<String> register(@RequestBody RegisterRequestDto request) {
        log.info("POST /api/auth/register - username: {}", request.getUsername());
        try {
            authService.register(request.getUsername(), request.getFullName(), request.getEmail(), request.getPassword(), request.getPhone());
            log.info("User registered successfully: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
        } catch (RuntimeException e) {
            log.warn("Registration failed for username {}: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/login") // Handles POST requests to /api/auth/login for user login
    public ResponseEntity<String> login(@RequestBody LoginRequestDto request) {
        log.info("POST /api/auth/login - username: {}", request.getUsername());
        try {
            String token = authService.login(request.getUsername(), request.getPassword());
            log.info("Login successful for username: {}", request.getUsername());
            return ResponseEntity.ok(token);
        } catch (RuntimeException e) {
            log.warn("Login failed for username {}: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDto request) {
        log.info("POST /api/auth/forgot-password - email: {}", request.getEmail());
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok("If an account exists with that email, a reset code has been sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequestDto request) {
        log.info("POST /api/auth/reset-password");
        try {
            authService.resetPassword(request.getToken(), request.getNewPassword());
            log.info("Password reset successfully");
            return ResponseEntity.ok("Password reset successfully.");
        } catch (RuntimeException e) {
            log.warn("Password reset failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/forgot-username")
    public ResponseEntity<String> forgotUsername(@Valid @RequestBody ForgotUsernameRequestDto request) {
        log.info("POST /api/auth/forgot-username - email: {}", request.getEmail());
        try {
            authService.forgotUsername(request.getEmail());
            log.info("Username email sent for: {}", request.getEmail());
            return ResponseEntity.ok("Your username has been sent to your email address.");
        } catch (org.springframework.web.server.ResponseStatusException e) {
            log.warn("Forgot username failed: {}", e.getReason());
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        }
    }
}
