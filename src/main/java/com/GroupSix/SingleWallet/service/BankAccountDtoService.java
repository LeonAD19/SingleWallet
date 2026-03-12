package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class for handling Bank Account operations.
 * This service acts as a wrapper around the Mock Wells Fargo API service.
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@Service
public class BankAccountDtoService {
    
    private final MockWellsFargoService mockWellsFargoService;
    
    public BankAccountDtoService(MockWellsFargoService mockWellsFargoService) {
        this.mockWellsFargoService = mockWellsFargoService;
    }
    
    /**
     * Get all accounts for a user
     * @param username Username to fetch accounts for
     * @return List of BankAccountDto objects
     */
    public List<BankAccountDto> getAccountsByUsername(String username) {
        return mockWellsFargoService.getAccountsByUsername(username);
    }
    
    /**
     * Get a specific account by account number
     * @param accountNumber Account number to fetch
     * @return BankAccountDto object or null if not found
     */
    public BankAccountDto getAccount(String accountNumber) {
        return mockWellsFargoService.getAccountByNumber(accountNumber);
    }
    
    /**
     * Validate if an account exists and is active
     * @param accountNumber Account number to validate
     * @return true if account is valid, false otherwise
     */
    public boolean validateAccount(String accountNumber) {
        return mockWellsFargoService.validateAccount(accountNumber);
    }
    
    /**
     * Get balance for a specific account
     * @param accountNumber Account number to fetch balance for
     * @return Balance amount or null if account not found
     */
    public Double getBalance(String accountNumber) {
        return mockWellsFargoService.getBalance(accountNumber);
    }
    
    /**
     * Transfer funds between two accounts
     * @param fromAccount Source account number
     * @param toAccount Destination account number
     * @param amount Amount to transfer
     * @return true if transfer successful
     * @throws RuntimeException if accounts don't exist or insufficient funds
     */
    public boolean transferFunds(String fromAccount, String toAccount, double amount) {
        return mockWellsFargoService.transfer(fromAccount, toAccount, amount);
    }
}
