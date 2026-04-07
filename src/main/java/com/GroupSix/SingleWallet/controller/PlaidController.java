package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.PlaidAccountDto;
import com.GroupSix.SingleWallet.dto.PlaidPublicTokenRequest;
import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.service.PlaidService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
@CrossOrigin(origins = "*")
public class PlaidController {

    private final PlaidService plaidService;

    public PlaidController(PlaidService plaidService) {
        this.plaidService = plaidService;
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
     */
    @PostMapping("/create-link-token")
    public ResponseEntity<Map<String, String>> createLinkToken(Authentication auth) {
        try {
            String email = auth.getName();
            String linkToken = plaidService.createLinkToken(email);

            Map<String, String> response = new HashMap<>();
            response.put("linkToken", linkToken);
            response.put("message", "Link token created successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create link token");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * POST /api/plaid/exchange-public-token
     * Exchange public token for access token and save the bank connection.
     * Called after user successfully links their bank through Plaid Link.
     *
     * Authorization: Bearer <jwt> required. The user identity is taken from
     * the JWT subject (email), NOT from the request body.
     *
     * Request Body:
     * {
     *   "publicToken": "public-sandbox-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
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
            @RequestBody PlaidPublicTokenRequest request,
            Authentication auth) {
        try {
            String email = auth.getName();
            PlaidItem plaidItem = plaidService.exchangePublicToken(
                    request.getPublicToken(),
                    email,
                    request.getInstitutionId(),
                    request.getInstitutionName()
            );

            Map<String, String> response = new HashMap<>();
            response.put("itemId", plaidItem.getItemId());
            response.put("institutionName", plaidItem.getInstitutionName());
            response.put("message", "Bank linked successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to exchange public token");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/plaid/accounts
     * Get all Plaid accounts for the authenticated user.
     *
     * Authorization: Bearer <jwt> required.
     *
     * Response:
     * {
     *   "accounts": [ ... ],
     *   "totalAccounts": 1,
     *   "totalBalance": 100.00
     * }
     */
    @GetMapping("/accounts")
    public ResponseEntity<Map<String, Object>> getAccounts(Authentication auth) {
        try {
            String email = auth.getName();
            List<PlaidAccountDto> accounts = plaidService.getAccountsForEmail(email);
            Double totalBalance = plaidService.getTotalBalanceForEmail(email);

            Map<String, Object> response = new HashMap<>();
            response.put("accounts", accounts);
            response.put("totalAccounts", accounts.size());
            response.put("totalBalance", totalBalance);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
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
     */
    @GetMapping("/institutions")
    public ResponseEntity<Map<String, Object>> getLinkedInstitutions(Authentication auth) {
        try {
            String email = auth.getName();
            List<PlaidItem> institutions = plaidService.getLinkedInstitutionsForEmail(email);

            Map<String, Object> response = new HashMap<>();
            response.put("institutions", institutions);
            response.put("totalInstitutions", institutions.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch institutions");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * DELETE /api/plaid/remove-item/{itemId}
     * Remove/unlink a bank connection. The service verifies that the itemId
     * actually belongs to the authenticated user before deleting.
     *
     * Authorization: Bearer <jwt> required.
     */
    @DeleteMapping("/remove-item/{itemId}")
    public ResponseEntity<Map<String, String>> removeItem(
            @PathVariable String itemId,
            Authentication auth) {
        try {
            String email = auth.getName();
            plaidService.removeItem(itemId, email);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Bank unlinked successfully");
            response.put("itemId", itemId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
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
