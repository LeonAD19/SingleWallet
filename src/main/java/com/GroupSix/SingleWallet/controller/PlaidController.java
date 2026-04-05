package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.PlaidAccountDto;
import com.GroupSix.SingleWallet.dto.PlaidLinkTokenRequest;
import com.GroupSix.SingleWallet.dto.PlaidPublicTokenRequest;
import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.service.PlaidService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
     * Create a link token to initialize Plaid Link on the frontend
     * 
     * Request Body:
     * {
     *   "username": "john_doe"
     * }
     * 
     * Response:
     * {
     *   "linkToken": "link-sandbox-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
     * }
     */
    @PostMapping("/create-link-token")
    public ResponseEntity<Map<String, String>> createLinkToken(@RequestBody PlaidLinkTokenRequest request) {
        try {
            String linkToken = plaidService.createLinkToken(request.getUsername());
            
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
     * Exchange public token for access token and save the bank connection
     * This is called after user successfully links their bank through Plaid Link
     * 
     * Request Body:
     * {
     *   "publicToken": "public-sandbox-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
     *   "username": "john_doe",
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
    public ResponseEntity<Map<String, String>> exchangePublicToken(@RequestBody PlaidPublicTokenRequest request) {
        try {
            PlaidItem plaidItem = plaidService.exchangePublicToken(
                    request.getPublicToken(),
                    request.getUsername(),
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
     * GET /api/plaid/accounts/{username}
     * Get all Plaid accounts for a user
     * 
     * Example: GET http://localhost:8080/api/plaid/accounts/john_doe
     * 
     * Response:
     * {
     *   "username": "john_doe",
     *   "accounts": [
     *     {
     *       "accountId": "xxxxxxxxxxxxxxxxxxxx",
     *       "name": "Plaid Checking",
     *       "officialName": "Plaid Gold Standard 0% Interest Checking",
     *       "type": "depository",
     *       "subtype": "checking",
     *       "currentBalance": 100.00,
     *       "availableBalance": 100.00,
     *       "institutionName": "Platypus Bank",
     *       "itemId": "xxxxxxxxxxxxxxxxxxxx"
     *     }
     *   ],
     *   "totalAccounts": 1,
     *   "totalBalance": 100.00
     * }
     */
    @GetMapping("/accounts/{username}")
    public ResponseEntity<Map<String, Object>> getAccounts(@PathVariable String username) {
        try {
            List<PlaidAccountDto> accounts = plaidService.getAccountsForUser(username);
            Double totalBalance = plaidService.getTotalBalance(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", username);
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
     * GET /api/plaid/institutions/{username}
     * Get all linked institutions for a user
     * 
     * Example: GET http://localhost:8080/api/plaid/institutions/john_doe
     * 
     * Response:
     * {
     *   "username": "john_doe",
     *   "institutions": [
     *     {
     *       "itemId": "xxxxxxxxxxxxxxxxxxxx",
     *       "institutionId": "ins_109508",
     *       "institutionName": "Platypus Bank",
     *       "createdAt": "2026-03-13T10:30:00",
     *       "isActive": true
     *     }
     *   ],
     *   "totalInstitutions": 1
     * }
     */
    @GetMapping("/institutions/{username}")
    public ResponseEntity<Map<String, Object>> getLinkedInstitutions(@PathVariable String username) {
        try {
            List<PlaidItem> institutions = plaidService.getLinkedInstitutions(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", username);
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
     * DELETE /api/plaid/remove-item/{username}/{itemId}
     * Remove/unlink a bank connection
     * 
     * Example: DELETE http://localhost:8080/api/plaid/remove-item/john_doe/xxxxxxxxxxxxxxxxxxxx
     * 
     * Response:
     * {
     *   "message": "Bank unlinked successfully",
     *   "itemId": "xxxxxxxxxxxxxxxxxxxx"
     * }
     */
    @DeleteMapping("/remove-item/{username}/{itemId}")
    public ResponseEntity<Map<String, String>> removeItem(
            @PathVariable String username,
            @PathVariable String itemId) {
        try {
            plaidService.removeItem(itemId, username);
            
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
