package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.dto.UserAccountDto;
import com.GroupSix.SingleWallet.service.MockBankOfAmericaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Bank of America Mock API endpoints.
 * Base URL: http://localhost:8080/api/bankofamerica
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@RestController
@RequestMapping("/api/bankofamerica")
public class BankOfAmericaController {
    
    private final MockBankOfAmericaService mockBankOfAmericaService;
    
    public BankOfAmericaController(MockBankOfAmericaService mockBankOfAmericaService) {
        this.mockBankOfAmericaService = mockBankOfAmericaService;
    }
    
    @GetMapping("/accounts/user/{username}")
    public ResponseEntity<UserAccountDto> getAccountsByUser(@PathVariable String username) {
        try {
            List<BankAccountDto> accounts = mockBankOfAmericaService.getAccountsByUsername(username);
            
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
        BankAccountDto account = mockBankOfAmericaService.getAccountByNumber(accountNumber);
        
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        return ResponseEntity.ok(account);
    }
    
    @GetMapping("/accounts/{accountNumber}/balance")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable String accountNumber) {
        Double balance = mockBankOfAmericaService.getBalance(accountNumber);
        
        if (balance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("balance", balance);
        response.put("bank", "Bank of America");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/accounts/{accountNumber}/validate")
    public ResponseEntity<Map<String, Object>> validateAccount(@PathVariable String accountNumber) {
        boolean isValid = mockBankOfAmericaService.validateAccount(accountNumber);
        
        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("valid", isValid);
        response.put("bank", "Bank of America");
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/accounts")
    public ResponseEntity<BankAccountDto> createAccount(@RequestBody Map<String, Object> request) {
        try {
            String username = (String) request.get("username");
            String accountNumber = (String) request.get("accountNumber");
            double balance = ((Number) request.get("balance")).doubleValue();
            
            BankAccountDto account = mockBankOfAmericaService.createAccount(username, accountNumber, balance);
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
            boolean success = mockBankOfAmericaService.updateBalance(accountNumber, newBalance);
            
            if (!success) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("accountNumber", accountNumber);
            response.put("newBalance", newBalance);
            response.put("success", true);
            response.put("bank", "Bank of America");
            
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
            
            mockBankOfAmericaService.transfer(fromAccount, toAccount, amount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transfer completed successfully");
            response.put("fromAccount", fromAccount);
            response.put("toAccount", toAccount);
            response.put("amount", amount);
            response.put("bank", "Bank of America");
            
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
        List<BankAccountDto> accounts = mockBankOfAmericaService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }
    
    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> resetData() {
        mockBankOfAmericaService.resetData();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Bank of America mock data reset successfully");
        
        return ResponseEntity.ok(response);
    }
}
