package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Mock Chase Bank API Service - Simulates Chase external bank API.
 * Provides sandbox environment for development and testing.
 * All data is stored in-memory and resets on application restart.
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@Service
public class MockChaseService {
    
    private final Map<String, BankAccountDto> accounts;
    private final Map<String, List<String>> userAccountMapping;
    
    public MockChaseService() {
        this.accounts = new ConcurrentHashMap<>();
        this.userAccountMapping = new ConcurrentHashMap<>();
        initializeSampleData();
    }
    
    /**
     * Initialize sample Chase accounts for testing
     */
    private void initializeSampleData() {
        // User with accounts at both Wells Fargo and Chase
        addAccount("john_doe", "CH200456789012", 8234.75);
        addAccount("john_doe", "CH200456789013", 3200.00);
        
        // User with only Chase account
        addAccount("jane_smith", "CH300567890123", 15430.50);
        addAccount("jane_smith", "CH300567890124", 7800.25);
        
        // Demo user - Chase accounts
        addAccount("demo_user", "CH400678901234", 5000.00);
        addAccount("demo_user", "CH400678901235", 18500.75);
        
        // Multi-bank user
        addAccount("multi_bank_user", "CH500789012345", 12000.00);
        addAccount("multi_bank_user", "CH500789012346", 4500.50);
    }
    
    private void addAccount(String username, String accountNumber, double balance) {
        BankAccountDto account = new BankAccountDto();
        account.setAccountNumber(accountNumber);
        account.setBalance(balance);
        account.setBankName("Chase");
        
        accounts.put(accountNumber, account);
        userAccountMapping.computeIfAbsent(username, k -> new ArrayList<>()).add(accountNumber);
    }
    
    public List<BankAccountDto> getAccountsByUsername(String username) {
        simulateNetworkDelay();
        List<String> accountNumbers = userAccountMapping.getOrDefault(username, Collections.emptyList());
        return accountNumbers.stream()
                .map(accounts::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    public BankAccountDto getAccountByNumber(String accountNumber) {
        simulateNetworkDelay();
        return accounts.get(accountNumber);
    }
    
    public Double getBalance(String accountNumber) {
        simulateNetworkDelay();
        BankAccountDto account = accounts.get(accountNumber);
        return account != null ? account.getBalance() : null;
    }
    
    public boolean validateAccount(String accountNumber) {
        simulateNetworkDelay();
        return accounts.containsKey(accountNumber);
    }
    
    public BankAccountDto createAccount(String username, String accountNumber, double initialBalance) {
        if (accounts.containsKey(accountNumber)) {
            throw new RuntimeException("Account number already exists");
        }
        addAccount(username, accountNumber, initialBalance);
        return accounts.get(accountNumber);
    }
    
    public boolean updateBalance(String accountNumber, double newBalance) {
        simulateNetworkDelay();
        BankAccountDto account = accounts.get(accountNumber);
        if (account != null) {
            account.setBalance(newBalance);
            return true;
        }
        return false;
    }
    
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
    
    public List<BankAccountDto> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }
    
    public void resetData() {
        accounts.clear();
        userAccountMapping.clear();
        initializeSampleData();
    }
    
    private void simulateNetworkDelay() {
        try {
            Thread.sleep(60 + (long) (Math.random() * 140));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
