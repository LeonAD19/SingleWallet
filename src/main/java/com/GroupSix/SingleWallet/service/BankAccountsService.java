/*  Author: Leon Altamirano
    Date: 4/6/2026
    Description: Service that persists Plaid accounts into the bank_accounts table.
    Calls PlaidService to fetch live account data via Plaid /accounts/get, then
    upserts each account so we don't create duplicates on re-sync.
 */
package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountResponseDto;
import com.GroupSix.SingleWallet.dto.PlaidAccountDto;
import com.GroupSix.SingleWallet.model.Bank_Accounts;
import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.BankAccountsRepository;
import com.GroupSix.SingleWallet.repository.PlaidItemRepository;
import com.GroupSix.SingleWallet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BankAccountsService {

    private static final Logger log = LoggerFactory.getLogger(BankAccountsService.class);

    private final BankAccountsRepository bankAccountsRepository;
    private final PlaidItemRepository plaidItemRepository;
    private final UserRepository userRepository;
    private final PlaidService plaidService;

    public BankAccountsService(BankAccountsRepository bankAccountsRepository,
                               PlaidItemRepository plaidItemRepository,
                               UserRepository userRepository,
                               PlaidService plaidService) {
        this.bankAccountsRepository = bankAccountsRepository;
        this.plaidItemRepository = plaidItemRepository;
        this.userRepository = userRepository;
        this.plaidService = plaidService;
    }

    /**
     * Sync all accounts for a single Plaid item (one institution connection).
     * Called right after exchangePublicToken so a fresh link populates bank_accounts.
     */
    @Transactional
    public List<Bank_Accounts> syncAccountsForItem(PlaidItem plaidItem) throws IOException {
        List<PlaidAccountDto> plaidAccounts = plaidService.getAccountsForItem(plaidItem);
        List<Bank_Accounts> saved = new ArrayList<>();

        for (PlaidAccountDto dto : plaidAccounts) {
            saved.add(upsertAccount(plaidItem, dto));
        }
        return saved;
    }

    /**
     * Sync every linked institution for the authenticated user. Caller passes the
     * email pulled from the JWT principal (never a path variable) so a logged-in
     * user can only ever sync their OWN accounts — closes the IDOR hole that
     * existed when the username came from the URL.
     */
    @Transactional
    public List<Bank_Accounts> syncAccountsForEmail(String email) throws IOException {
        log.info("Syncing bank accounts for email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        List<PlaidItem> items = plaidItemRepository.findByUserAndIsActiveTrue(user);
        List<Bank_Accounts> all = new ArrayList<>();
        for (PlaidItem item : items) {
            all.addAll(syncAccountsForItem(item));
        }
        log.info("Total bank accounts synced for email {}: {}", email, all.size());
        return all;
    }

    /**
     * Insert a new bank_accounts row, or update balance/name on an existing one.
     * Plaid account ids are globally unique, so they're our duplicate key.
     */
    private Bank_Accounts upsertAccount(PlaidItem plaidItem, PlaidAccountDto dto) {
        Optional<Bank_Accounts> existing =
                bankAccountsRepository.findByPlaidAccountId(dto.getAccountId());

        Bank_Accounts account = existing.orElseGet(Bank_Accounts::new);
        account.setUser(plaidItem.getUser());
        account.setPlaidItem(plaidItem);
        account.setPlaidAccountId(dto.getAccountId());
        account.setAccountName(dto.getName());
        account.setMask(deriveMask(dto));
        account.setBalance(dto.getCurrentBalance());
        // Plaid sandbox returns USD by default; persisted here for future multi-currency.
        account.setCurrency("USD");
        return bankAccountsRepository.save(account);
    }

    private String deriveMask(PlaidAccountDto dto) {
        // PlaidAccountDto doesn't expose mask today; fall back to last 4 of accountId
        // so the column is populated and the field stays meaningful in the UI.
        String id = dto.getAccountId();
        if (id == null || id.length() < 4) return null;
        return id.substring(id.length() - 4);
    }

    /**
     * Read stored bank_accounts for the authenticated user (no Plaid call).
     * Email comes from the JWT principal so a logged-in user can never read
     * another user's accounts. Returns DTOs so the controller never serializes
     * JPA entities directly; @Transactional keeps the Hibernate session open
     * while we map the lazy plaidItem -> institutionName.
     */
    @Transactional(readOnly = true)
    public List<BankAccountResponseDto> getStoredAccountsForEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        List<BankAccountResponseDto> result = new ArrayList<>();
        for (Bank_Accounts account : bankAccountsRepository.findByUser(user)) {
            result.add(BankAccountResponseDto.from(account));
        }
        return result;
    }
}
