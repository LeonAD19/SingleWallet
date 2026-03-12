package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Mock Bank of America API Service - Simulates BofA external bank API.
 * Provides sandbox environment for development and testing.
 * All data is stored in-memory and resets on application restart.
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@Service
public class MockBankOfAmericaService {
    
    private final Map<String, BankAccountDto> accounts;
    private final Map<String, List<String>> userAccountMapping;
    
    public MockBankOfAmericaService() {
        this.accounts = new ConcurrentHashMap<>();
        this.userAccountMapping = new ConcurrentHashMap<>();
        initializeSampleData();
    }
    
    /**
     * Initialize sample Bank of America accounts for testing
     */
    private void initializeSampleData() {
        // Users with BofA accounts
        addAccount("john_doe", "BA600123789456", 22100.50);
        
        addAccount("jane_smith", "BA700234890567", 9500.00);
        addAccount("jane_smith", "BA700234890568", 45000.75);
        
        // Demo user - BofA accounts  
        addAccount("demo_user", "BA800345901678", 3750.25);
        addAccount("demo_user", "BA800345901679", 28900.00);
        
        // Multi-bank user - has accounts at all three banks
        addAccount("multi_bank_user", "BA900456012789", 35000.00);
        addAccount("multi_bank_user", "BA900456012790", 8250.50);
        addAccount("multi_bank_user", "BA900456012791", 1500.00);
    }
    
    private void addAccount(String username, String accountNumber, double balance) {
        BankAccountDto account = new BankAccountDto();
        account.setAccountNumber(accountNumber);
        account.setBalance(balance);
        account.setBankName("Bank of America");
        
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
            Thread.sleep(70 + (long) (Math.random() * 160));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
