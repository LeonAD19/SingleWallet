package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.service.BankAggregatorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregated Wallet Controller - Main endpoint for the Single Wallet application.
 * Combines accounts from multiple banks (Wells Fargo, Chase, Bank of America)
 * into a unified view for each user.
 * 
 * Base URL: http://localhost:8080/api/wallet
 * 
 * This demonstrates the core value proposition: One wallet, all your banks.
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@RestController
@RequestMapping("/api/wallet")
public class WalletAggregatorController {
    
    private final BankAggregatorService bankAggregatorService;
    
    public WalletAggregatorController(BankAggregatorService bankAggregatorService) {
        this.bankAggregatorService = bankAggregatorService;
    }
    
    /**
     * GET /api/wallet/user/{username}
     * Get all accounts for a user across all banks
     * Returns accounts grouped by bank name
     * 
     * Example: GET http://localhost:8080/api/wallet/user/multi_bank_user
     */
    @GetMapping("/user/{username}")
    public ResponseEntity<Map<String, Object>> getUserWallet(@PathVariable String username) {
        try {
            Map<String, List<BankAccountDto>> accountsByBank = 
                    bankAggregatorService.getAllAccountsByUsername(username);
            
            if (accountsByBank.isEmpty()) {
                Map<String, Object> emptyResponse = new HashMap<>();
                emptyResponse.put("username", username);
                emptyResponse.put("message", "No accounts found");
                emptyResponse.put("accounts", accountsByBank);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyResponse);
            }
            
            double totalBalance = bankAggregatorService.getTotalBalance(username);
            Map<String, Integer> accountCounts = bankAggregatorService.getAccountCountsByBank(username);
            Map<String, Double> balancesByBank = bankAggregatorService.getBalancesByBank(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", username);
            response.put("accounts", accountsByBank);
            response.put("summary", Map.of(
                    "totalBalance", totalBalance,
                    "totalAccounts", accountsByBank.values().stream()
                            .mapToInt(List::size)
                            .sum(),
                    "accountCountsByBank", accountCounts,
                    "balancesByBank", balancesByBank,
                    "connectedBanks", accountsByBank.keySet()
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/wallet/user/{username}/flat
     * Get all accounts for a user as a flat list (not grouped by bank)
     * Useful for displaying all accounts in a single view
     * 
     * Example: GET http://localhost:8080/api/wallet/user/john_doe/flat
     */
    @GetMapping("/user/{username}/flat")
    public ResponseEntity<Map<String, Object>> getUserAccountsFlat(@PathVariable String username) {
        try {
            List<BankAccountDto> allAccounts = bankAggregatorService.getAllAccountsFlat(username);
            
            if (allAccounts.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            double totalBalance = bankAggregatorService.getTotalBalance(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", username);
            response.put("accounts", allAccounts);
            response.put("totalAccounts", allAccounts.size());
            response.put("totalBalance", totalBalance);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/wallet/user/{username}/summary
     * Get summary of user's financial position across all banks
     * 
     * Example: GET http://localhost:8080/api/wallet/user/multi_bank_user/summary
     */
    @GetMapping("/user/{username}/summary")
    public ResponseEntity<Map<String, Object>> getUserSummary(@PathVariable String username) {
        try {
            double totalBalance = bankAggregatorService.getTotalBalance(username);
            Map<String, Integer> accountCounts = bankAggregatorService.getAccountCountsByBank(username);
            Map<String, Double> balancesByBank = bankAggregatorService.getBalancesByBank(username);
            
            if (accountCounts.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            int totalAccounts = accountCounts.values().stream()
                    .mapToInt(Integer::intValue)
                    .sum();
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", username);
            response.put("totalBalance", totalBalance);
            response.put("totalAccounts", totalAccounts);
            response.put("connectedBanks", accountCounts.keySet());
            response.put("accountCountsByBank", accountCounts);
            response.put("balancesByBank", balancesByBank);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/wallet/account/{accountNumber}
     * Find an account by account number across all banks
     * Returns the account details and which bank it belongs to
     * 
     * Example: GET http://localhost:8080/api/wallet/account/WF100123456789
     */
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<Map<String, Object>> findAccount(@PathVariable String accountNumber) {
        try {
            Map<String, Object> result = bankAggregatorService.findAccountAcrossBanks(accountNumber);
            
            if (result == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Account not found");
                error.put("accountNumber", accountNumber);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * POST /api/wallet/reset-all
     * Reset all mock data across all banks (testing endpoint)
     * 
     * Example: POST http://localhost:8080/api/wallet/reset-all
     */
    @PostMapping("/reset-all")
    public ResponseEntity<Map<String, String>> resetAllBanks() {
        try {
            bankAggregatorService.resetAllBanks();
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "All bank data reset successfully");
            response.put("banks", "Wells Fargo, Chase, Bank of America");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
