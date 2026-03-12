package com.GroupSix.SingleWallet.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit tests for JwtFilter — tests the HTTP filter logic using Mockito to fake HTTP requests and JwtService
public class JwtFilterTest {
    // Mockito creates fake versions of these so we don't need a real HTTP server or JWT parser
    @Mock private JwtService jwtService;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private FilterChain filterChain;

    private JwtFilter jwtFilter;

    // Runs before each test — activates mocks, creates the filter, and clears any leftover auth state
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        jwtFilter = new JwtFilter(jwtService);
        SecurityContextHolder.clearContext();
    }

// Test: no Authorization header → request passes through, no authentication set
@Test
    void testDoFilterInternal_ValidToken() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
}

// Test: non-Bearer header (like "Basic") → filter ignores it, no authentication set
@Test
    void testDoFilterInternal_InvalidToken() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Basic credentials");

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

// Test: valid Bearer token → filter validates it and sets the user as authenticated
@Test
    void testValidBearerTokenSetsAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer good .jwt token");
        when(jwtService.validateToken("good .jwt token")).thenReturn("user@example.com");

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("user@example.com", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }

// Test: invalid Bearer token → validateToken throws, filter catches it, no authentication set
@Test
    void testInvalidBearerTokenDoesNotSetAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer bad .jwt token");
        when(jwtService.validateToken("bad .jwt token")).thenThrow(new RuntimeException("Invalid token"));

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
    
// Test: verify the "Bearer " prefix is correctly stripped before passing token to validateToken
@Test
    void testTokenExtractedWithoutBearerPrefix() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer abc.def.ghi");
        when(jwtService.validateToken("abc.def.ghi")).thenReturn("test@example.com");

        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(jwtService).validateToken("abc.def.ghi");
    }
}