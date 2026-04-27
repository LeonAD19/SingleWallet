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
import com.GroupSix.SingleWallet.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// @RestController: Tells spring to treat this class as a REST controller, which means it will handle HTTP requests and return JSON responses
// @RequestMapping("/api/auth"): All endpoints in this controller will be prefixed with /api/auth, so the full paths will be /api/auth/register and /api/auth/login
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService; // AuthService is injected into the controller to handle authentication operations

    // Constructor for AuthController that takes an AuthService as a parameter, allowing Spring to inject the service when creating the controller
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register") // Handles POST requests to /api/auth/register for user registration
    public ResponseEntity<String> register(@RequestBody RegisterRequestDto request) {
        try {
            authService.register(request.getUsername(), request.getFullName(), request.getEmail(), request.getPassword(), request.getPhone());
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
        } catch (RuntimeException e) {
            // AuthService throws RuntimeException for duplicate email or username
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/login") // Handles POST requests to /api/auth/login for user login
    public ResponseEntity<String> login(@RequestBody LoginRequestDto request) {
        try {
            String token = authService.login(request.getUsername(), request.getPassword());
            return ResponseEntity.ok(token);
        } catch (RuntimeException e) {
            // AuthService throws RuntimeException for user not found or wrong password
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }
}
    
