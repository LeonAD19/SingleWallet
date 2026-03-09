/*  Author: Leon Altamirano
    Date: 2024-06-01
    Description: This class defines a custom filter for validating JWT tokens in incoming HTTP requests.
    The JwtFilter extends OncePerRequestFilter, which ensures that the filter is executed once per request. 
    The filter checks for the presence of an Authorization header, validates the JWT token using the JwtService,
 */
package com.GroupSix.SingleWallet.config;

import java.io.IOException;
import java.util.ArrayList;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
// JwtFilter is a custom filter that intercepts incoming HTTP requests to validate JWT tokens
public class JwtFilter extends OncePerRequestFilter {

    // JwtService handles the actual token validation logic
    private final JwtService jwtService;

    // Spring injects JwtService via constructor
    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    // This method is called for each incoming HTTP request to perform the filtering logic
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

                // Read the Authorization header from the incoming request
                String authHeader = request.getHeader("Authorization");
                
                // Only process if the header exists and follows the "Bearer <token>" format
                if (authHeader != null && authHeader.startsWith("Bearer ")) {

                    // Extract the token
                    String token = authHeader.substring(7);
                    
                     try {
                        // Validate the token and extract the email (or username) from it
                        String email = jwtService.validateToken(token);
                        
                        // If the token is valid and we got an email, tell spring security that the user is authenticated
                        if (email != null) {
                            UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(email, null, new ArrayList<>());
                            
                            // Set the authentication in the security context so that Spring Security knows the user is authenticated
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        }
                    } catch (Exception e) {
                        // Token is invalid or expired — continue as unauthenticated (Spring Security will return 401/403)
                    }
                }

                // Continue the filter chain to allow the request to proceed to the next filter or the controller
                filterChain.doFilter(request, response);
    }    
}
