/*  Author: Leon Altamirano
    Date: 4/6/2026
    Description: REST controller for the bank_accounts table. Provides endpoints
    to sync a user's accounts from Plaid into the database, and to read the
    persisted accounts back out for the dashboard. Identity is always derived
    from the JWT principal — never from a path variable — so a logged-in user
    can only ever act on their OWN accounts.
 */
package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.BankAccountResponseDto;
import com.GroupSix.SingleWallet.model.Bank_Accounts;
import com.GroupSix.SingleWallet.service.BankAccountsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bank-accounts")
public class BankAccountsController {

    private static final Logger log = LoggerFactory.getLogger(BankAccountsController.class);

    private final BankAccountsService bankAccountsService;

    public BankAccountsController(BankAccountsService bankAccountsService) {
        this.bankAccountsService = bankAccountsService;
    }

    /**
     * POST /api/bank-accounts/sync
     * Call Plaid /accounts/get for every linked institution belonging to the
     * authenticated user and upsert each account into the bank_accounts table.
     * Call this right after a successful /api/plaid/exchange-public-token, and
     * again whenever the user clicks a "Refresh" button on the dashboard.
     *
     * Authorization: Bearer <jwt> required. The user identity is taken from the
     * JWT subject (email), so it cannot be spoofed via the URL.
     */
    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> syncAccounts(Authentication auth) {
        String email = auth.getName();
        log.info("POST /api/bank-accounts/sync - user: {}", email);
        try {
            List<Bank_Accounts> synced = bankAccountsService.syncAccountsForEmail(email);
            log.info("Synced {} bank accounts for user: {}", synced.size(), email);
            Map<String, Object> response = new HashMap<>();
            response.put("syncedAccounts", synced.size());
            response.put("message", "Accounts synced successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to sync bank accounts for user {}: {}", email, e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to sync accounts");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/bank-accounts
     * Read the persisted bank_accounts rows for the authenticated user (no live
     * Plaid call). Use this for fast dashboard reads after the data has been
     * synced once.
     *
     * Authorization: Bearer <jwt> required.
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getStoredBankAccounts(Authentication auth) {
        String email = auth.getName();
        log.info("GET /api/bank-accounts - user: {}", email);
        try {
            List<BankAccountResponseDto> accounts = bankAccountsService.getStoredAccountsForEmail(email);
            log.info("Returning {} stored bank accounts for user: {}", accounts.size(), email);
            Map<String, Object> response = new HashMap<>();
            response.put("accounts", accounts);
            response.put("totalAccounts", accounts.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch stored bank accounts for user {}: {}", email, e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch stored bank accounts");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
