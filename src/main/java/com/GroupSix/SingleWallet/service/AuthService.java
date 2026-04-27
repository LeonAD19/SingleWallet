/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: This class contains the business logic for authentication related operations.
    It handles user registration and login, including password encoding and JWT token generation.
 */

package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.config.JwtService;
import com.GroupSix.SingleWallet.dto.UpdateUserProfileRequestDto;
import com.GroupSix.SingleWallet.dto.UserProfileDto;
import com.GroupSix.SingleWallet.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.GroupSix.SingleWallet.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/* @Service: Tells Spring that this class is a service component, 
which means it will contain business logic and can be injected into other components like controllers
*/
@Service
public class AuthService {
    // Dependencies for the AuthService, including UserRepository for database operations,
    // PasswordEncoder for hashing passwords, and JwtService for generating JWT tokens
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    // Constructor for AuthService that takes UserRepository, PasswordEncoder, JwtService, and EmailService as parameters,
    // allowing Spring to inject these dependencies when creating the service
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

// Method to handle user registration. It checks if the email or username is already in use, 
// hashes the password, and saves the new user to the database.
public void register(String username, String fullName, String email, String password, String phone) {
    String normalizedUsername = normalize(username);
    String normalizedEmail = normalize(email);

    if (userRepository.existsByEmail(normalizedEmail)) {
        throw new RuntimeException("Email already in use");
        }

    if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
        throw new RuntimeException("Username already in use");
        }

    String hashedPassword = passwordEncoder.encode(password);

    User user = new User();
    user.setUsername(normalizedUsername);
    user.setFullName(fullName);
    user.setEmail(normalizedEmail);
    user.setPassword(hashedPassword);
    user.setPhone(phone);
    userRepository.save(user);

}

/*Method to handle user login. It retrieves the user by username.
Checks if the provided password matches the stored hashed password, and if valid
generates and returns a JWT token for the user.
*/
public String login(String username, String password) {

    User user = userRepository.findByUsernameIgnoreCase(normalize(username))
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        return jwtService.generateToken(user.getEmail());
    }

public UserProfileDto getProfile(String username, String authenticatedEmail) {
        User user = findByUsernameOrThrow(username);
        ensureOwner(user, authenticatedEmail);
        return toProfileDto(user);
    }

public UserProfileDto updateProfile(String username, UpdateUserProfileRequestDto request, String authenticatedEmail) {
        User user = findByUsernameOrThrow(username);
        ensureOwner(user, authenticatedEmail);

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName().trim());
        }

        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }

        if (request.getEmail() != null) {
            String normalizedEmail = normalize(request.getEmail());

            if (!normalizedEmail.equalsIgnoreCase(user.getEmail())) {
                if (userRepository.existsByEmail(normalizedEmail)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
                }
                user.setEmail(normalizedEmail);
            }
        }

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        User saved = userRepository.save(user);
        return toProfileDto(saved);
    }

public void verifyCurrentPassword(String username, String password, String authenticatedEmail) {
        User user = findByUsernameOrThrow(username);
        ensureOwner(user, authenticatedEmail);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
    }

private User findByUsernameOrThrow(String username) {
        return userRepository.findByUsernameIgnoreCase(normalize(username))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

private void ensureOwner(User user, String authenticatedEmail) {
        if (authenticatedEmail == null || authenticatedEmail.isBlank() || !user.getEmail().equalsIgnoreCase(authenticatedEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to access this profile");
        }
    }

private UserProfileDto toProfileDto(User user) {
        return new UserProfileDto(user.getUsername(), user.getFullName(), user.getEmail(), user.getPhone());
    }

private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

@Transactional
public void forgotPassword(String email) {
    System.out.println(">>> FORGOT PASSWORD: looking up email=" + normalize(email));
    User user = userRepository.findByEmail(normalize(email))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No account found with that email"));

    String token = String.valueOf(100000 + new Random().nextInt(900000));
    user.setResetToken(token);
    user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(5));
    userRepository.save(user);
    System.out.println(">>> FORGOT PASSWORD: token saved for " + normalize(email));

    try {
        emailService.sendPasswordResetEmail(user.getEmail(), token);
    } catch (Exception e) {
        System.err.println(">>> FORGOT PASSWORD EMAIL FAILED: " + e.getMessage());
    }
}

public void resetPassword(String token, String newPassword) {
    User user = userRepository.findByResetToken(token)
            .orElseThrow(() -> new RuntimeException("Invalid or expired reset token"));

    if (user.getResetTokenExpiry() == null || LocalDateTime.now().isAfter(user.getResetTokenExpiry())) {
        throw new RuntimeException("Reset token has expired");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    user.setResetToken(null);
    user.setResetTokenExpiry(null);
    userRepository.save(user);
}
    

}
