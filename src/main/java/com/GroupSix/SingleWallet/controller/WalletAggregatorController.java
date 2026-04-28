package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.service.BankAggregatorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregated Wallet Controller - Main endpoint for the Single Wallet application.
 * All account data comes from Plaid. Identity is derived from the JWT principal
 * so a logged-in user can only ever see their own accounts.
 *
 * Base URL: http://localhost:8080/api/wallet
 *
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026 (updated 4/7/2026 — migrated to Plaid)
 */
@RestController
@RequestMapping("/api/wallet")
public class WalletAggregatorController {

    private final BankAggregatorService bankAggregatorService;

    public WalletAggregatorController(BankAggregatorService bankAggregatorService) {
        this.bankAggregatorService = bankAggregatorService;
    }

    /**
     * GET /api/wallet
     * Get all accounts for the authenticated user grouped by institution name.
     * Authorization: Bearer <jwt> required.
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getUserWallet(Authentication auth) {
        try {
            String email = auth.getName();
            Map<String, List<BankAccountDto>> accountsByBank =
                    bankAggregatorService.getAllAccountsByUsername(email);

            if (accountsByBank.isEmpty()) {
                Map<String, Object> emptyResponse = new HashMap<>();
                emptyResponse.put("message", "No accounts found. Link a bank via /api/plaid/create-link-token.");
                emptyResponse.put("accounts", accountsByBank);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyResponse);
            }

            double totalBalance = bankAggregatorService.getTotalBalance(email);
            Map<String, Integer> accountCounts = bankAggregatorService.getAccountCountsByBank(email);
            Map<String, Double> balancesByBank = bankAggregatorService.getBalancesByBank(email);

            Map<String, Object> response = new HashMap<>();
            response.put("accounts", accountsByBank);
            response.put("summary", Map.of(
                    "totalBalance", totalBalance,
                    "totalAccounts", accountsByBank.values().stream().mapToInt(List::size).sum(),
                    "accountCountsByBank", accountCounts,
                    "balancesByBank", balancesByBank,
                    "connectedBanks", accountsByBank.keySet()
            ));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch wallet");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/wallet/flat
     * Get all accounts as a flat list (not grouped by institution).
     * Authorization: Bearer <jwt> required.
     */
    @GetMapping("/flat")
    public ResponseEntity<Map<String, Object>> getUserAccountsFlat(Authentication auth) {
        try {
            String email = auth.getName();
            List<BankAccountDto> allAccounts = bankAggregatorService.getAllAccountsFlat(email);

            if (allAccounts.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            double totalBalance = bankAggregatorService.getTotalBalance(email);

            Map<String, Object> response = new HashMap<>();
            response.put("accounts", allAccounts);
            response.put("totalAccounts", allAccounts.size());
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
     * GET /api/wallet/summary
     * Get a financial summary (totals and counts per institution).
     * Authorization: Bearer <jwt> required.
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getUserSummary(Authentication auth) {
        try {
            String email = auth.getName();
            double totalBalance = bankAggregatorService.getTotalBalance(email);
            Map<String, Integer> accountCounts = bankAggregatorService.getAccountCountsByBank(email);
            Map<String, Double> balancesByBank = bankAggregatorService.getBalancesByBank(email);

            if (accountCounts.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            int totalAccounts = accountCounts.values().stream().mapToInt(Integer::intValue).sum();

            Map<String, Object> response = new HashMap<>();
            response.put("totalBalance", totalBalance);
            response.put("totalAccounts", totalAccounts);
            response.put("connectedBanks", accountCounts.keySet());
            response.put("accountCountsByBank", accountCounts);
            response.put("balancesByBank", balancesByBank);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch summary");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
