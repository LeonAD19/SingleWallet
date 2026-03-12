package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Mock Wells Fargo API Service - Simulates external bank API without real API keys.
 * This service provides a sandbox environment for development and testing.
 * All data is stored in-memory and resets when the application restarts.
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@Service
public class MockWellsFargoService {
    
    // In-memory storage simulating Wells Fargo's database
    private final Map<String, BankAccountDto> accounts;
    private final Map<String, List<String>> userAccountMapping;
    
    public MockWellsFargoService() {
        this.accounts = new ConcurrentHashMap<>();
        this.userAccountMapping = new ConcurrentHashMap<>();
        initializeSampleData();
    }
    
    /**
     * Initialize sample accounts for testing
     */
    private void initializeSampleData() {
        // Sample User 1: john_doe - Multiple accounts
        addAccount("john_doe", "WF100123456789", 5432.50);
        addAccount("john_doe", "WF100123456790", 12500.75);
        addAccount("john_doe", "WF100123456791", 890.00);
        
        // Sample User 2: jane_smith - Single checking account
        addAccount("jane_smith", "WF200987654321", 8750.25);
        
        // Sample User 3: demo_user - Various balances for testing
        addAccount("demo_user", "WF300111111111", 1000.00);
        addAccount("demo_user", "WF300222222222", 25000.50);
        addAccount("demo_user", "WF300333333333", 100.25);
        
        // Test accounts with edge cases
        addAccount("test_user", "WF400000000001", 0.00);        // Zero balance
        addAccount("test_user", "WF400000000002", 999999.99);   // High balance
    }
    
    /**
     * Helper method to add an account
     */
    private void addAccount(String username, String accountNumber, double balance) {
        BankAccountDto account = new BankAccountDto();
        account.setAccountNumber(accountNumber);
        account.setBalance(balance);
        account.setBankName("Wells Fargo");
        
        accounts.put(accountNumber, account);
        userAccountMapping.computeIfAbsent(username, k -> new ArrayList<>()).add(accountNumber);
    }
    
    /**
     * Fetch all accounts for a given username
     * Simulates: GET /api/external/wells-fargo/accounts?username={username}
     */
    public List<BankAccountDto> getAccountsByUsername(String username) {
        simulateNetworkDelay();
        
        List<String> accountNumbers = userAccountMapping.getOrDefault(username, Collections.emptyList());
        return accountNumbers.stream()
                .map(accounts::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    /**
     * Fetch a specific account by account number
     * Simulates: GET /api/external/wells-fargo/accounts/{accountNumber}
     */
    public BankAccountDto getAccountByNumber(String accountNumber) {
        simulateNetworkDelay();
        return accounts.get(accountNumber);
    }
    
    /**
     * Get account balance
     * Simulates: GET /api/external/wells-fargo/accounts/{accountNumber}/balance
     */
    public Double getBalance(String accountNumber) {
        simulateNetworkDelay();
        BankAccountDto account = accounts.get(accountNumber);
        return account != null ? account.getBalance() : null;
    }
    
    /**
     * Validate if account exists
     * Simulates: GET /api/external/wells-fargo/accounts/{accountNumber}/validate
     */
    public boolean validateAccount(String accountNumber) {
        simulateNetworkDelay();
        return accounts.containsKey(accountNumber);
    }
    
    /**
     * Create a new account (for testing purposes)
     * Simulates: POST /api/external/wells-fargo/accounts
     */
    public BankAccountDto createAccount(String username, String accountNumber, double initialBalance) {
        if (accounts.containsKey(accountNumber)) {
            throw new RuntimeException("Account number already exists");
        }
        
        addAccount(username, accountNumber, initialBalance);
        return accounts.get(accountNumber);
    }
    
    /**
     * Update account balance (simulates transactions)
     * Simulates: PUT /api/external/wells-fargo/accounts/{accountNumber}/balance
     */
    public boolean updateBalance(String accountNumber, double newBalance) {
        simulateNetworkDelay();
        BankAccountDto account = accounts.get(accountNumber);
        if (account != null) {
            account.setBalance(newBalance);
            return true;
        }
        return false;
    }
    
    /**
     * Transfer money between accounts
     * Simulates: POST /api/external/wells-fargo/transfer
     */
    public boolean transfer(String fromAccount, String toAccount, double amount) {
        simulateNetworkDelay();
        
        BankAccountDto from = accounts.get(fromAccount);
        BankAccountDto to = accounts.get(toAccount);
        
        if (from == null || to == null) {
            throw new RuntimeException("One or both accounts not found");
        }
        
        if (from.getBalance() < amount) {
            throw new RuntimeException("Insufficient funds");
        }
        
        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);
        
        return true;
    }
    
    /**
     * Get all accounts (admin endpoint for testing)
     */
    public List<BankAccountDto> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }
    
    /**
     * Reset all data to initial state
     */
    public void resetData() {
        accounts.clear();
        userAccountMapping.clear();
        initializeSampleData();
    }
    
    /**
     * Simulates network latency for realistic API behavior
     */
    private void simulateNetworkDelay() {
        try {
            // Random delay between 50-200ms
            Thread.sleep(50 + (long) (Math.random() * 150));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
