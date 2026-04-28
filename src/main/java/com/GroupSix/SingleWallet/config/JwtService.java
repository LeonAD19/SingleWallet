/*
   Author: Leon Altamirano
   Date: 3/9/2026
   Description: This class handles all JWT creation and validation for the application.
 */
package com.GroupSix.SingleWallet.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.Key;
import java.util.Date;

// Handles all JWT creation and validation for the application
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    //Pulls jwt secret from application.properties
    @Value("${jwt.secret}")
    
    //String containing the secret key used for signing JWTs
    private String secretKey;

    private final long expirationMillis = 3600000; // 1 hour for jwt expiration

    // Method to get the signing key from the secret key
    private Key getKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    // Method to generate a JWT token for a given email
    public String generateToken(String email) {
        log.debug("Generating JWT token for email: {}", email);
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMillis))
                .signWith(getKey())
                .compact();
    }
    
    // Method to validate a JWT token and return the email if valid
    public String validateToken(String token) {
        try {
            String email = Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
            log.debug("JWT validated for email: {}", email);
            return email;
        } catch (Exception e) {
            log.warn("JWT validation error: {}", e.getMessage());
            throw new RuntimeException("Invalid token");
        }
    }
    
}
