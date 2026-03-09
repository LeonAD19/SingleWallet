/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: This class contains the business logic for authentication related operations.
    It handles user registration and login, including password encoding and JWT token generation.
 */

package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.config.JwtService;
import com.GroupSix.SingleWallet.model.User;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.GroupSix.SingleWallet.repository.UserRepository;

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

    // Constructor for AuthService that takes UserRepository, PasswordEncoder, and JwtService as parameters,
    // allowing Spring to inject these dependencies when creating the service
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

// Method to handle user registration. It checks if the email or username is already in use, 
// hashes the password, and saves the new user to the database.
public void register(String username,String email, String password) { 
    if (userRepository.existsByEmail(email)) {
        throw new RuntimeException("Email already in use");
        }

    if (userRepository.existsByUsername(username)) {
        throw new RuntimeException("Username already in use");
        }

    // Hash the password using the PasswordEncoder before saving it to the database    
    String hashedPassword = passwordEncoder.encode(password);
    
    // Create a new User object and set its fields, then saves it to the database
    User user = new User();
    user.setUsername(username);
    user.setEmail(email);
    user.setPassword(hashedPassword);
    userRepository.save(user);

}

/*Method to handle user login. It retrieves the user by email.
Checks if the provided password matches the stored hashed password, and if valid
generates and returns a JWT token for the user.
*/
public String login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        return jwtService.generateToken(email);
    }

}
