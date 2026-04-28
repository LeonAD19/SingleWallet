/* Author: Leon Altamirano
   Date: 3/9/2026
   Description: This class configures the security settings for the application, including JWT filter integration.
*/
package com.GroupSix.SingleWallet.config;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

@Configuration // Marks this class as a configuration class for Spring
@EnableWebSecurity // Enables Spring Security
public class SecurityConfig {

    // Inject the JwtFilter to be used in the security filter chain
    private final JwtFilter jwtFilter;

    // Constructor for SecurityConfig that makes Jwtfilter available
    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    // Provides a bean for password encoding using BCrypt, storing passwords
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Bean for configuring the security filter chain, which defines how HTTP requests are secured
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Enable CORS with the configuration defined below
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // Disable CSRF protection since we're using JWTs for stateless authentication
            .csrf(csrf -> csrf.disable())
            // Configure session management to be stateless (no server-side sessions)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            // Allow H2 console to be displayed in frames (required for H2 console UI)
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
            .authorizeHttpRequests(auth -> auth
                // /api/auth/register and /api/auth/login are public
                .requestMatchers("/api/auth/**").permitAll()
                // Mock bank APIs - open for development/testing (disable in production)
                .requestMatchers("/api/wellsfargo/**").permitAll()
                .requestMatchers("/api/chase/**").permitAll()
                .requestMatchers("/api/bankofamerica/**").permitAll()
                .requestMatchers("/api/wallet/**").permitAll()
                // Plaid health check is the only Plaid endpoint that's public.
                // All other /api/plaid/** and /api/bank-accounts/** endpoints require
                // JWT — identity is derived from the authenticated principal in the
                // controller, never from a URL path variable or request body.
                .requestMatchers("/api/plaid/health").permitAll()
                // H2 Console for development
                .requestMatchers("/h2-console/**").permitAll()
                // Require authentication for JWT
                .anyRequest().authenticated()
            );
            
            // Add the JwtFilter before the UsernamePasswordAuthenticationFilter in the filter chain
            // This ensures that JWT validation happens before Spring Security's default authentication processing
            http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Configure CORS to allow frontend requests from different origins
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Use origin patterns instead of exact origins — handles slight variations
        // (e.g. different ports during development, 127.0.0.1 vs localhost)
        configuration.addAllowedOriginPattern("http://localhost:*");
        configuration.addAllowedOriginPattern("http://127.0.0.1:*");
        // Allow all common HTTP methods
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        // Allow all headers (including Authorization for JWT)
        configuration.addAllowedHeader("*");
        // Expose headers the frontend may need
        configuration.addExposedHeader("Authorization");
        // Allow credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);
        // Cache preflight response for 1 hour
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Apply this configuration to all endpoints
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
