package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.dto.UserAccountDto;
import com.GroupSix.SingleWallet.service.MockWellsFargoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Wells Fargo Mock API endpoints.
 * Use these endpoints with Postman to test bank account operations.
 * 
 * Base URL: http://localhost:8080/api/wellsfargo
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@RestController
@RequestMapping("/api/wellsfargo")
public class WellsFargoController {
    
    private final MockWellsFargoService mockWellsFargoService;
    
    public WellsFargoController(MockWellsFargoService mockWellsFargoService) {
        this.mockWellsFargoService = mockWellsFargoService;
    }
    
    /**
     * GET /api/wellsfargo/accounts/user/{username}
     * Get all bank accounts for a specific user
     * 
     * Example: GET http://localhost:8080/api/wellsfargo/accounts/user/john_doe
     */
    @GetMapping("/accounts/user/{username}")
    public ResponseEntity<UserAccountDto> getAccountsByUser(@PathVariable String username) {
        try {
            List<BankAccountDto> accounts = mockWellsFargoService.getAccountsByUsername(username);
            
            if (accounts.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(null);
            }
            
            UserAccountDto userAccount = new UserAccountDto();
            userAccount.setUsername(username);
            userAccount.setBankAccounts(accounts);
            
            return ResponseEntity.ok(userAccount);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/wellsfargo/accounts/{accountNumber}
     * Get details of a specific account
     * 
     * Example: GET http://localhost:8080/api/wellsfargo/accounts/WF100123456789
     */
    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<BankAccountDto> getAccount(@PathVariable String accountNumber) {
        BankAccountDto account = mockWellsFargoService.getAccountByNumber(accountNumber);
        
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        return ResponseEntity.ok(account);
    }
    
    /**
     * GET /api/wellsfargo/accounts/{accountNumber}/balance
     * Get balance for a specific account
     * 
     * Example: GET http://localhost:8080/api/wellsfargo/accounts/WF100123456789/balance
     */
    @GetMapping("/accounts/{accountNumber}/balance")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable String accountNumber) {
        Double balance = mockWellsFargoService.getBalance(accountNumber);
        
        if (balance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("balance", balance);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /api/wellsfargo/accounts/{accountNumber}/validate
     * Validate if an account exists
     * 
     * Example: GET http://localhost:8080/api/wellsfargo/accounts/WF100123456789/validate
     */
    @GetMapping("/accounts/{accountNumber}/validate")
    public ResponseEntity<Map<String, Object>> validateAccount(@PathVariable String accountNumber) {
        boolean isValid = mockWellsFargoService.validateAccount(accountNumber);
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("valid", isValid);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * POST /api/wellsfargo/accounts
     * Create a new account (for testing)
     * 
     * Request Body:
     * {
     *   "username": "new_user",
     *   "accountNumber": "WF500000000001",
     *   "balance": 1000.00
     * }
     * 
     * Example: POST http://localhost:8080/api/wellsfargo/accounts
     */
    @PostMapping("/accounts")
    public ResponseEntity<BankAccountDto> createAccount(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            String accountNumber = (String) request.get("accountNumber");
            double balance = ((Number) request.get("balance")).doubleValue();
            
            BankAccountDto account = mockWellsFargoService.createAccount(username, accountNumber, balance);
            return ResponseEntity.status(HttpStatus.CREATED).body(account);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * PUT /api/wellsfargo/accounts/{accountNumber}/balance
     * Update account balance (simulates deposit/withdrawal)
     * 
     * Request Body:
     * {
     *   "newBalance": 5000.00
     * }
     * 
     * Example: PUT http://localhost:8080/api/wellsfargo/accounts/WF100123456789/balance
     */
    @PutMapping("/accounts/{accountNumber}/balance")
    public ResponseEntity<Map<String, Object>> updateBalance(
            @PathVariable String accountNumber,
            @RequestBody Map<String, Object> request) {
        try {
            double newBalance = ((Number) request.get("newBalance")).doubleValue();
            boolean success = mockWellsFargoService.updateBalance(accountNumber, newBalance);
            
            if (!success) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("accountNumber", accountNumber);
            response.put("newBalance", newBalance);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * POST /api/wellsfargo/transfer
     * Transfer money between accounts
     * 
     * Request Body:
     * {
     *   "fromAccount": "WF100123456789",
     *   "toAccount": "WF100123456790",
     *   "amount": 500.00
     * }
     * 
     * Example: POST http://localhost:8080/api/wellsfargo/transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transfer(@RequestBody Map<String, Object> request) {
        try {
            String fromAccount = (String) request.get("fromAccount");
            String toAccount = (String) request.get("toAccount");
            double amount = ((Number) request.get("amount")).doubleValue();
            
            mockWellsFargoService.transfer(fromAccount, toAccount, amount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transfer completed successfully");
            response.put("fromAccount", fromAccount);
            response.put("toAccount", toAccount);
            response.put("amount", amount);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    /**
     * GET /api/wellsfargo/accounts
     * Get all accounts (admin/testing endpoint)
     * 
     * Example: GET http://localhost:8080/api/wellsfargo/accounts
     */
    @GetMapping("/accounts")
    public ResponseEntity<List<BankAccountDto>> getAllAccounts() {
        List<BankAccountDto> accounts = mockWellsFargoService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }
    
    /**
     * POST /api/wellsfargo/reset
     * Reset all data to initial state (testing endpoint)
     * 
     * Example: POST http://localhost:8080/api/wellsfargo/reset
     */
    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> resetData() {
        mockWellsFargoService.resetData();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Mock data reset successfully");
        
        return ResponseEntity.ok(response);
    }
}
