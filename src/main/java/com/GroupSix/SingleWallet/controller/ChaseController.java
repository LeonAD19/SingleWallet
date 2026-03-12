package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.dto.UserAccountDto;
import com.GroupSix.SingleWallet.service.MockChaseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Chase Bank Mock API endpoints.
 * Base URL: http://localhost:8080/api/chase
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@RestController
@RequestMapping("/api/chase")
public class ChaseController {
    
    private final MockChaseService mockChaseService;
    
    public ChaseController(MockChaseService mockChaseService) {
        this.mockChaseService = mockChaseService;
    }
    
    @GetMapping("/accounts/user/{username}")
    public ResponseEntity<UserAccountDto> getAccountsByUser(@PathVariable String username) {
        try {
            List<BankAccountDto> accounts = mockChaseService.getAccountsByUsername(username);
            
            if (accounts.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            
            UserAccountDto userAccount = new UserAccountDto();
            userAccount.setUsername(username);
            userAccount.setBankAccounts(accounts);
            
            return ResponseEntity.ok(userAccount);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<BankAccountDto> getAccount(@PathVariable String accountNumber) {
        BankAccountDto account = mockChaseService.getAccountByNumber(accountNumber);
        
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        return ResponseEntity.ok(account);
    }
    
    @GetMapping("/accounts/{accountNumber}/balance")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable String accountNumber) {
        Double balance = mockChaseService.getBalance(accountNumber);
        
        if (balance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("balance", balance);
        response.put("bank", "Chase");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/accounts/{accountNumber}/validate")
    public ResponseEntity<Map<String, Object>> validateAccount(@PathVariable String accountNumber) {
        boolean isValid = mockChaseService.validateAccount(accountNumber);
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("valid", isValid);
        response.put("bank", "Chase");
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/accounts")
    public ResponseEntity<BankAccountDto> createAccount(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            String accountNumber = (String) request.get("accountNumber");
            double balance = ((Number) request.get("balance")).doubleValue();
            
            BankAccountDto account = mockChaseService.createAccount(username, accountNumber, balance);
            return ResponseEntity.status(HttpStatus.CREATED).body(account);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/accounts/{accountNumber}/balance")
    public ResponseEntity<Map<String, Object>> updateBalance(
            @PathVariable String accountNumber,
            @RequestBody Map<String, Object> request) {
        try {
            double newBalance = ((Number) request.get("newBalance")).doubleValue();
            boolean success = mockChaseService.updateBalance(accountNumber, newBalance);
            
            if (!success) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("accountNumber", accountNumber);
            response.put("newBalance", newBalance);
            response.put("success", true);
            response.put("bank", "Chase");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transfer(@RequestBody Map<String, Object> request) {
        try {
            String fromAccount = (String) request.get("fromAccount");
            String toAccount = (String) request.get("toAccount");
            double amount = ((Number) request.get("amount")).doubleValue();
            
            mockChaseService.transfer(fromAccount, toAccount, amount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transfer completed successfully");
            response.put("fromAccount", fromAccount);
            response.put("toAccount", toAccount);
            response.put("amount", amount);
            response.put("bank", "Chase");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    @GetMapping("/accounts")
    public ResponseEntity<List<BankAccountDto>> getAllAccounts() {
        List<BankAccountDto> accounts = mockChaseService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }
    
    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> resetData() {
        mockChaseService.resetData();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Chase mock data reset successfully");
        
        return ResponseEntity.ok(response);
    }
}
