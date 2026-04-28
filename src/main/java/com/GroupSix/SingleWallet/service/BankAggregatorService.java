package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.dto.PlaidAccountDto;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bank Aggregator Service - Combines accounts from all Plaid-linked institutions.
 * Replaces the former mock-bank approach; all data now comes from the live Plaid API.
 *
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026 (updated 4/7/2026 — migrated to Plaid)
 */
@Service
public class BankAggregatorService {

    private final PlaidService plaidService;

    public BankAggregatorService(PlaidService plaidService) {
        this.plaidService = plaidService;
    }

    // Convert a PlaidAccountDto to the lighter BankAccountDto used by the wallet views.
    private BankAccountDto toDto(PlaidAccountDto p) {
        BankAccountDto dto = new BankAccountDto();
        dto.setAccountNumber(p.getAccountId());
        dto.setBalance(p.getCurrentBalance() != null ? p.getCurrentBalance() : 0.0);
        dto.setBankName(p.getInstitutionName());
        return dto;
    }

    /**
     * Get all accounts for the authenticated user grouped by institution name.
     * @param email Email pulled from the JWT principal
     */
    public Map<String, List<BankAccountDto>> getAllAccountsByUsername(String email) throws IOException {
        List<PlaidAccountDto> plaidAccounts = plaidService.getAccountsForEmail(email);
        Map<String, List<BankAccountDto>> accountsByBank = new HashMap<>();
        for (PlaidAccountDto p : plaidAccounts) {
            String bank = p.getInstitutionName() != null ? p.getInstitutionName() : "Unknown";
            accountsByBank.computeIfAbsent(bank, k -> new ArrayList<>()).add(toDto(p));
        }
        return accountsByBank;
    }

    /**
     * Get all accounts as a flat list (regardless of institution).
     * @param email Email pulled from the JWT principal
     */
    public List<BankAccountDto> getAllAccountsFlat(String email) throws IOException {
        List<PlaidAccountDto> plaidAccounts = plaidService.getAccountsForEmail(email);
        List<BankAccountDto> result = new ArrayList<>();
        for (PlaidAccountDto p : plaidAccounts) {
            result.add(toDto(p));
        }
        return result;
    }

    /**
     * Calculate total balance across all linked institutions.
     * @param email Email pulled from the JWT principal
     */
    public double getTotalBalance(String email) throws IOException {
        return plaidService.getTotalBalanceForEmail(email);
    }

    /**
     * Get total balance per institution.
     * @param email Email pulled from the JWT principal
     */
    public Map<String, Double> getBalancesByBank(String email) throws IOException {
        List<PlaidAccountDto> plaidAccounts = plaidService.getAccountsForEmail(email);
        Map<String, Double> balances = new HashMap<>();
        for (PlaidAccountDto p : plaidAccounts) {
            String bank = p.getInstitutionName() != null ? p.getInstitutionName() : "Unknown";
            double balance = p.getCurrentBalance() != null ? p.getCurrentBalance() : 0.0;
            balances.merge(bank, balance, Double::sum);
        }
        return balances;
    }

    /**
     * Get account count per institution.
     * @param email Email pulled from the JWT principal
     */
    public Map<String, Integer> getAccountCountsByBank(String email) throws IOException {
        List<PlaidAccountDto> plaidAccounts = plaidService.getAccountsForEmail(email);
        Map<String, Integer> counts = new HashMap<>();
        for (PlaidAccountDto p : plaidAccounts) {
            String bank = p.getInstitutionName() != null ? p.getInstitutionName() : "Unknown";
            counts.merge(bank, 1, Integer::sum);
        }
        return counts;
    }
}
