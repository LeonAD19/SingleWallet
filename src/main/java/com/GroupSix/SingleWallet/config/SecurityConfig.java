package com.GroupSix.SingleWallet.config;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
    
    // Bean for authentication manager, which is used to authenticate user credentials
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Bean for configuring the security filter chain, which defines how HTTP requests are secured
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF protection since we're using JWTs for stateless authentication
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Allow unauthenticated access to any endpoint
                .requestMatchers("/auth/**").permitAll()
                // Require authentication for JWT
                .anyRequest().authenticated()
            );
            
            // Add the JwtFilter before the UsernamePasswordAuthenticationFilter in the filter chain
            // This ensures that JWT validation happens before Spring Security's default authentication processing
            http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
