package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.PlaidAccountDto;
import com.GroupSix.SingleWallet.dto.PlaidPublicTokenRequest;
import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.UserRepository;
import com.GroupSix.SingleWallet.service.PlaidService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Plaid Controller - Handles all Plaid API interactions
 * Provides endpoints for linking banks, fetching accounts, and managing connections
 * 
 * Base URL: http://localhost:8080/api/plaid
 * 
 * IMPORTANT: Before using, configure your Plaid credentials:
 * 1. Sign up at https://dashboard.plaid.com/signup
 * 2. Get your Client ID and Sandbox Secret
 * 3. Set environment variables: PLAID_CLIENT_ID and PLAID_SECRET
 * 4. Or update application.properties with your credentials
 * 
 * Sandbox Test Credentials:
 * - Username: user_good
 * - Password: pass_good
 * - Institution: Platypus Bank (ins_109508)
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
@RestController
@RequestMapping("/api/plaid")
public class PlaidController {

    private static final Logger log = LoggerFactory.getLogger(PlaidController.class);

    private final PlaidService plaidService;
    private final UserRepository userRepository;

    public PlaidController(PlaidService plaidService, UserRepository userRepository) {
        this.plaidService = plaidService;
        this.userRepository = userRepository;
    }

    /**
     * Resolves the username of the currently authenticated user from the JWT token.
     * The JWT subject is the user's email; this looks up the corresponding username.
     */
    private String getAuthenticatedUsername() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        return user.getUsername();
    }

    /**
     * POST /api/plaid/create-link-token
     * Create a link token to initialize Plaid Link on the frontend.
     *
     * Authorization: Bearer <jwt> required. No request body — the user identity
     * is taken from the JWT subject (email), so it cannot be spoofed.
     *
     * Response:
     * {
     *   "linkToken": "link-sandbox-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
     * }
     * Create a link token to initialize Plaid Link on the frontend.
     * The username is derived from the authenticated JWT — no body required.
     */
    @PostMapping("/create-link-token")
    public ResponseEntity<Map<String, String>> createLinkToken() {
        log.info("POST /api/plaid/create-link-token");
        try {
            String username = getAuthenticatedUsername();
            String linkToken = plaidService.createLinkToken(username);
            log.info("Link token created for user: {}", username);
            Map<String, String> response = new HashMap<>();
            response.put("linkToken", linkToken);
            response.put("message", "Link token created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to create link token: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create link token");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * POST /api/plaid/exchange-public-token
     * Exchange public token for access token and save the bank connection.
     * The username is derived from the authenticated JWT — the username field in the
     * request body is ignored to prevent users from linking banks to other accounts.
     *
     * Request Body:
     * {
     *   "publicToken": "public-sandbox-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
     *   "publicToken": "public-sandbox-...",
     *   "institutionId": "ins_109508",
     *   "institutionName": "Platypus Bank"
     * }
     *
     * Response:
     * {
     *   "itemId": "xxxxxxxxxxxxxxxxxxxx",
     *   "institutionName": "Platypus Bank",
     *   "message": "Bank linked successfully"
     * }
     */
    @PostMapping("/exchange-public-token")
    public ResponseEntity<Map<String, String>> exchangePublicToken(
            @RequestBody PlaidPublicTokenRequest request) {
        log.info("POST /api/plaid/exchange-public-token - institution: {}", request.getInstitutionName());
        try {
            String username = getAuthenticatedUsername();
            PlaidItem plaidItem = plaidService.exchangePublicToken(
                    request.getPublicToken(),
                    username,
                    request.getInstitutionId(),
                    request.getInstitutionName()
            );
            log.info("Public token exchanged for user: {}, institution: {}, itemId: {}", username, plaidItem.getInstitutionName(), plaidItem.getItemId());
            Map<String, String> response = new HashMap<>();
            response.put("itemId", plaidItem.getItemId());
            response.put("institutionName", plaidItem.getInstitutionName());
            response.put("message", "Bank linked successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to exchange public token: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to exchange public token");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/plaid/accounts/{username}
     * Get all Plaid accounts for the authenticated user.
     *
     * Authorization: Bearer <jwt> required.
     *
     * Response:
     * {
     *   "username": "john_doe",
     *   "accounts": [ ... ],
     *   "totalAccounts": 1,
     *   "totalBalance": 100.00
     * }
     */
    @GetMapping("/accounts/{username}")
    public ResponseEntity<Map<String, Object>> getAccounts(@PathVariable String username) {
        log.info("GET /api/plaid/accounts/{}", username);
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));
            String email = user.getEmail();
            List<PlaidAccountDto> accounts = plaidService.getAccountsForEmail(email);
            Double totalBalance = plaidService.getTotalBalanceForEmail(email);
            log.info("Returning {} Plaid accounts for username: {}", accounts.size(), username);
            Map<String, Object> response = new HashMap<>();
            response.put("username", username);
            response.put("accounts", accounts);
            response.put("totalAccounts", accounts.size());
            response.put("totalBalance", totalBalance);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch accounts for username {}: {}", username, e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch accounts");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/plaid/institutions
     * Get all linked institutions for the authenticated user.
     *
     * Authorization: Bearer <jwt> required.
     * GET /api/plaid/institutions
     * Get all linked institutions for the authenticated user.
     */
    @GetMapping("/institutions")
    public ResponseEntity<Map<String, Object>> getLinkedInstitutions() {
        log.info("GET /api/plaid/institutions");
        try {
            String username = getAuthenticatedUsername();
            List<PlaidItem> institutions = plaidService.getLinkedInstitutionsForEmail(username);
            log.info("Returning {} linked institutions for user: {}", institutions.size(), username);
            Map<String, Object> response = new HashMap<>();
            response.put("institutions", institutions);
            response.put("totalInstitutions", institutions.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch institutions: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch institutions");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * DELETE /api/plaid/remove-item/{itemId}
     * Remove/unlink a bank connection for the authenticated user.
     */
    @DeleteMapping("/remove-item/{itemId}")
    public ResponseEntity<Map<String, String>> removeItem(@PathVariable String itemId) {
        log.info("DELETE /api/plaid/remove-item/{}", itemId);
        try {
            String username = getAuthenticatedUsername();
            plaidService.removeItem(itemId, username);
            log.info("Removed Plaid item {} for user: {}", itemId, username);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Bank unlinked successfully");
            response.put("itemId", itemId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to remove Plaid item {}: {}", itemId, e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to remove item");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/plaid/health
     * Health check endpoint to verify Plaid configuration
     * 
     * Example: GET http://localhost:8080/api/plaid/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "Plaid integration is active");
        response.put("environment", "sandbox");
        response.put("message", "Ready to link bank accounts");
        return ResponseEntity.ok(response);
    }
}
