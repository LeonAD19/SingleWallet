package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bank Aggregator Service - Combines accounts from multiple banks into a single view.
 * This is the core service that demonstrates the "Single Wallet" concept.
 * Aggregates accounts from Wells Fargo, Chase, and Bank of America.
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
@Service
public class BankAggregatorService {
    
    private final MockWellsFargoService wellsFargoService;
    private final MockChaseService chaseService;
    private final MockBankOfAmericaService bankOfAmericaService;
    
    public BankAggregatorService(
            MockWellsFargoService wellsFargoService,
            MockChaseService chaseService,
            MockBankOfAmericaService bankOfAmericaService) {
        this.wellsFargoService = wellsFargoService;
        this.chaseService = chaseService;
        this.bankOfAmericaService = bankOfAmericaService;
    }
    
    /**
     * Get all accounts for a user across all supported banks
     * @param username Username to fetch accounts for
     * @return Map with bank names as keys and list of accounts as values
     */
    public Map<String, List<BankAccountDto>> getAllAccountsByUsername(String username) {
        Map<String, List<BankAccountDto>> accountsByBank = new HashMap<>();
        
        // Fetch from Wells Fargo
        List<BankAccountDto> wfAccounts = wellsFargoService.getAccountsByUsername(username);
        if (!wfAccounts.isEmpty()) {
            accountsByBank.put("Wells Fargo", wfAccounts);
        }
        
        // Fetch from Chase
        List<BankAccountDto> chaseAccounts = chaseService.getAccountsByUsername(username);
        if (!chaseAccounts.isEmpty()) {
            accountsByBank.put("Chase", chaseAccounts);
        }
        
        // Fetch from Bank of America
        List<BankAccountDto> bofaAccounts = bankOfAmericaService.getAccountsByUsername(username);
        if (!bofaAccounts.isEmpty()) {
            accountsByBank.put("Bank of America", bofaAccounts);
        }
        
        return accountsByBank;
    }
    
    /**
     * Get all accounts for a user as a flat list (regardless of bank)
     * @param username Username to fetch accounts for
     * @return Combined list of all accounts
     */
    public List<BankAccountDto> getAllAccountsFlat(String username) {
        List<BankAccountDto> allAccounts = new ArrayList<>();
        
        allAccounts.addAll(wellsFargoService.getAccountsByUsername(username));
        allAccounts.addAll(chaseService.getAccountsByUsername(username));
        allAccounts.addAll(bankOfAmericaService.getAccountsByUsername(username));
        
        return allAccounts;
    }
    
    /**
     * Calculate total balance across all banks for a user
     * @param username Username to calculate total for
     * @return Total balance across all accounts
     */
    public double getTotalBalance(String username) {
        List<BankAccountDto> allAccounts = getAllAccountsFlat(username);
        return allAccounts.stream()
                .mapToDouble(BankAccountDto::getBalance)
                .sum();
    }
    
    /**
     * Get account count by bank for a user
     * @param username Username to get counts for
     * @return Map with bank names and account counts
     */
    public Map<String, Integer> getAccountCountsByBank(String username) {
        Map<String, Integer> counts = new HashMap<>();
        
        int wfCount = wellsFargoService.getAccountsByUsername(username).size();
        int chaseCount = chaseService.getAccountsByUsername(username).size();
        int bofaCount = bankOfAmericaService.getAccountsByUsername(username).size();
        
        if (wfCount > 0) counts.put("Wells Fargo", wfCount);
        if (chaseCount > 0) counts.put("Chase", chaseCount);
        if (bofaCount > 0) counts.put("Bank of America", bofaCount);
        
        return counts;
    }
    
    /**
     * Get balance by bank for a user
     * @param username Username to get balances for
     * @return Map with bank names and total balance at each bank
     */
    public Map<String, Double> getBalancesByBank(String username) {
        Map<String, Double> balances = new HashMap<>();
        
        double wfBalance = wellsFargoService.getAccountsByUsername(username).stream()
                .mapToDouble(BankAccountDto::getBalance)
                .sum();
        
        double chaseBalance = chaseService.getAccountsByUsername(username).stream()
                .mapToDouble(BankAccountDto::getBalance)
                .sum();
        
        double bofaBalance = bankOfAmericaService.getAccountsByUsername(username).stream()
                .mapToDouble(BankAccountDto::getBalance)
                .sum();
        
        if (wfBalance > 0) balances.put("Wells Fargo", wfBalance);
        if (chaseBalance > 0) balances.put("Chase", chaseBalance);
        if (bofaBalance > 0) balances.put("Bank of America", bofaBalance);
        
        return balances;
    }
    
    /**
     * Get a specific account from any bank by account number
     * Searches across all banks
     * @param accountNumber Account number to find
     * @return BankAccountDto and bank name, or null if not found
     */
    public Map<String, Object> findAccountAcrossBanks(String accountNumber) {
        BankAccountDto account = null;
        String bankName = null;
        
        // Check Wells Fargo
        account = wellsFargoService.getAccountByNumber(accountNumber);
        if (account != null) {
            bankName = "Wells Fargo";
        }
        
        // Check Chase
        if (account == null) {
            account = chaseService.getAccountByNumber(accountNumber);
            if (account != null) {
                bankName = "Chase";
            }
        }
        
        // Check Bank of America
        if (account == null) {
            account = bankOfAmericaService.getAccountByNumber(accountNumber);
            if (account != null) {
                bankName = "Bank of America";
            }
        }
        
        if (account != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("account", account);
            result.put("bank", bankName);
            return result;
        }
        
        return null;
    }
    
    /**
     * Reset all mock data across all banks
     */
    public void resetAllBanks() {
        wellsFargoService.resetData();
        chaseService.resetData();
        bankOfAmericaService.resetData();
    }
}
