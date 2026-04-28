/*  Author: Leon Altamirano
    Date: 4/7/2026
    Description: REST controller for transactions. Provides endpoints to sync a
    user's transactions from Plaid into the database and to read them back out
    for the dashboard. Identity is always derived from the JWT principal — never
    from a path variable — so a logged-in user can only ever act on their OWN
    transactions.

    Endpoints:
      POST /api/transactions/sync                  — pull 90 days from Plaid, upsert all
      GET  /api/transactions                        — read all stored transactions for user
      GET  /api/transactions/account/{plaidAccountId} — read transactions for one account

    All three require a valid JWT (Bearer token in Authorization header).
    Plaid bank_accounts sync must have run at least once before /sync will return
    any data — transactions are matched to bank_accounts by plaid_account_id.
 */
package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.TransferRequestDto;
import com.GroupSix.SingleWallet.dto.TransferResponseDto;
import com.GroupSix.SingleWallet.dto.TransactionResponseDto;
import com.GroupSix.SingleWallet.service.TransactionService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/transactions")
public class TransactionController {

    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * POST /api/transactions/sync
     * Fetch the last 90 days of transactions from Plaid for every linked
     * institution and upsert them into the transactions table.
     *
     * Prerequisites: the user must have at least one active Plaid item
     * (linked bank) AND must have run POST /api/bank-accounts/sync first so
     * that bank_accounts rows exist to link against.
     *
     * Authorization: Bearer <jwt> required.
     */
    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> syncTransactions(Authentication auth) {
        String email = auth.getName();
        log.info("POST /api/transactions/sync - user: {}", email);
        try {
            int count = transactionService.syncTransactionsForEmail(email);
            log.info("Synced {} transactions for user: {}", count, email);
            Map<String, Object> response = new HashMap<>();
            response.put("syncedTransactions", count);
            response.put("message", "Transactions synced successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to sync transactions for user {}: {}", email, e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to sync transactions");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/transactions
     * Return all stored transactions for the authenticated user, newest first.
     * No live Plaid call — reads directly from the transactions table.
     *
     * Authorization: Bearer <jwt> required.
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getTransactions(Authentication auth) {
        String email = auth.getName();
        log.info("GET /api/transactions - user: {}", email);
        try {
            List<TransactionResponseDto> transactions =
                    transactionService.getStoredTransactionsForEmail(email);
            log.info("Returning {} transactions for user: {}", transactions.size(), email);
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions);
            response.put("totalTransactions", transactions.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch transactions for user {}: {}", email, e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch transactions");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/transactions/account/{plaidAccountId}
     * Return stored transactions for one specific bank account, newest first.
     * The service validates that the account belongs to the authenticated user
     * before returning any data — prevents reading another user's transactions
     * even if the plaidAccountId is known.
     *
     * Authorization: Bearer <jwt> required.
     */
    @GetMapping("/account/{plaidAccountId}")
    public ResponseEntity<Map<String, Object>> getTransactionsByAccount(
            @PathVariable String plaidAccountId,
            Authentication auth) {
        String email = auth.getName();
        log.info("GET /api/transactions/account/{} - user: {}", plaidAccountId, email);
        try {
            List<TransactionResponseDto> transactions =
                    transactionService.getStoredTransactionsForAccount(email, plaidAccountId);
            log.info("Returning {} transactions for account {} user: {}", transactions.size(), plaidAccountId, email);
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions);
            response.put("totalTransactions", transactions.size());
            response.put("plaidAccountId", plaidAccountId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch transactions for account {} user {}: {}", plaidAccountId, email, e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch transactions for account");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transferBetweenAccounts(
            @Valid @RequestBody TransferRequestDto request,
            Authentication auth) {
        try {
            String email = auth.getName();
            TransferResponseDto transfer = transactionService.transferBetweenAccounts(
                    email,
                    request.getFromPlaidAccountId(),
                    request.getToPlaidAccountId(),
                    request.getAmount(),
                    request.getNote()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", transfer.getMessage());
            response.put("transfer", transfer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Transfer failed");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}
