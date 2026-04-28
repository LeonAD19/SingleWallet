package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.dto.PlaidAccountDto;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for handling Bank Account operations.
 * Delegates to PlaidService for all live account data.
 *
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026 (updated 4/7/2026 — migrated to Plaid)
 */
@Service
public class BankAccountDtoService {

    private final PlaidService plaidService;

    public BankAccountDtoService(PlaidService plaidService) {
        this.plaidService = plaidService;
    }

    private BankAccountDto toDto(PlaidAccountDto p) {
        BankAccountDto dto = new BankAccountDto();
        dto.setAccountNumber(p.getAccountId());
        dto.setBalance(p.getCurrentBalance() != null ? p.getCurrentBalance() : 0.0);
        dto.setBankName(p.getInstitutionName());
        return dto;
    }

    /**
     * Get all accounts for the authenticated user.
     * @param email Email pulled from the JWT principal
     */
    public List<BankAccountDto> getAccountsByUsername(String email) throws IOException {
        List<PlaidAccountDto> plaidAccounts = plaidService.getAccountsForEmail(email);
        List<BankAccountDto> result = new ArrayList<>();
        for (PlaidAccountDto p : plaidAccounts) {
            result.add(toDto(p));
        }
        return result;
    }
}

