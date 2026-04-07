package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.config.PlaidConfig;
import com.GroupSix.SingleWallet.dto.PlaidAccountDto;
import com.GroupSix.SingleWallet.dto.PlaidTransactionDto;
import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.PlaidItemRepository;
import com.GroupSix.SingleWallet.repository.UserRepository;
import com.plaid.client.model.*;
import com.plaid.client.request.PlaidApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import retrofit2.Response;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service for Plaid API Integration
 * Handles Link token creation, public token exchange, and account fetching
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
@Service
public class PlaidService {

    private final PlaidApi plaidClient;
    private final PlaidConfig plaidConfig;
    private final PlaidItemRepository plaidItemRepository;
    private final UserRepository userRepository;

    public PlaidService(PlaidApi plaidClient, PlaidConfig plaidConfig, 
                       PlaidItemRepository plaidItemRepository, UserRepository userRepository) {
        this.plaidClient = plaidClient;
        this.plaidConfig = plaidConfig;
        this.plaidItemRepository = plaidItemRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a Link token for Plaid Link initialization.
     * Caller passes the email pulled from the JWT principal — never a path
     * variable or request body field — so a user can only ever create a link
     * token for themselves.
     */
    public String createLinkToken(String email) throws IOException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        LinkTokenCreateRequestUser linkUser = new LinkTokenCreateRequestUser()
                .clientUserId(user.getId().toString());

        LinkTokenCreateRequest request = new LinkTokenCreateRequest()
                .clientId(plaidConfig.getClientId())
                .secret(plaidConfig.getSecret())
                .clientName("SingleWallet")
                .user(linkUser)
                .products(Arrays.asList(Products.AUTH, Products.TRANSACTIONS))
                .countryCodes(Arrays.asList(CountryCode.US))
                .language("en");

        Response<LinkTokenCreateResponse> response = plaidClient
                .linkTokenCreate(request)
                .execute();

        if (response.isSuccessful() && response.body() != null) {
            return response.body().getLinkToken();
        } else {
            throw new RuntimeException("Failed to create link token: " + 
                    (response.errorBody() != null ? response.errorBody().string() : "Unknown error"));
        }
    }

    /**
     * Exchange public token for access token and store in database
     * This is called after user successfully links their bank via Plaid Link
     */
    @Transactional
    public PlaidItem exchangePublicToken(String publicToken, String email,
                                         String institutionId, String institutionName) throws IOException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        ItemPublicTokenExchangeRequest request = new ItemPublicTokenExchangeRequest()
                .clientId(plaidConfig.getClientId())
                .secret(plaidConfig.getSecret())
                .publicToken(publicToken);

        Response<ItemPublicTokenExchangeResponse> response = plaidClient
                .itemPublicTokenExchange(request)
                .execute();

        if (response.isSuccessful() && response.body() != null) {
            String accessToken = response.body().getAccessToken();
            String itemId = response.body().getItemId();

            // Check if item already exists
            if (plaidItemRepository.existsByItemId(itemId)) {
                throw new RuntimeException("This bank account is already linked");
            }

            // Create and save PlaidItem
            PlaidItem plaidItem = new PlaidItem(user, itemId, accessToken, institutionId, institutionName);
            return plaidItemRepository.save(plaidItem);
        } else {
            throw new RuntimeException("Failed to exchange public token: " + 
                    (response.errorBody() != null ? response.errorBody().string() : "Unknown error"));
        }
    }

    /**
     * Get all accounts for the authenticated user from Plaid.
     * Email is from the JWT principal — caller cannot read another user's data.
     */
    public List<PlaidAccountDto> getAccountsForEmail(String email) throws IOException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        List<PlaidItem> plaidItems = plaidItemRepository.findByUserAndIsActiveTrue(user);
        List<PlaidAccountDto> allAccounts = new ArrayList<>();

        for (PlaidItem item : plaidItems) {
            List<PlaidAccountDto> accounts = getAccountsForItem(item);
            allAccounts.addAll(accounts);
        }

        return allAccounts;
    }

    /**
     * Get accounts for a specific Plaid item
     */
    public List<PlaidAccountDto> getAccountsForItem(PlaidItem plaidItem) throws IOException {
        AccountsGetRequest request = new AccountsGetRequest()
                .clientId(plaidConfig.getClientId())
                .secret(plaidConfig.getSecret())
                .accessToken(plaidItem.getAccessToken());

        Response<AccountsGetResponse> response = plaidClient
                .accountsGet(request)
                .execute();

        if (response.isSuccessful() && response.body() != null) {
            List<PlaidAccountDto> accountDtos = new ArrayList<>();

            for (AccountBase account : response.body().getAccounts()) {
                PlaidAccountDto dto = new PlaidAccountDto();
                dto.setAccountId(account.getAccountId());
                dto.setName(account.getName());
                dto.setOfficialName(account.getOfficialName());
                dto.setType(account.getType().getValue());
                dto.setSubtype(account.getSubtype() != null ? account.getSubtype().getValue() : null);
                
                if (account.getBalances() != null) {
                    dto.setCurrentBalance(account.getBalances().getCurrent());
                    dto.setAvailableBalance(account.getBalances().getAvailable());
                }
                
                dto.setInstitutionName(plaidItem.getInstitutionName());
                dto.setItemId(plaidItem.getItemId());
                
                accountDtos.add(dto);
            }

            return accountDtos;
        } else {
            throw new RuntimeException("Failed to get accounts: " + 
                    (response.errorBody() != null ? response.errorBody().string() : "Unknown error"));
        }
    }

    /**
     * Get balance for all accounts belonging to the authenticated user.
     */
    public Double getTotalBalanceForEmail(String email) throws IOException {
        List<PlaidAccountDto> accounts = getAccountsForEmail(email);
        return accounts.stream()
                .map(PlaidAccountDto::getCurrentBalance)
                .filter(balance -> balance != null)
                .mapToDouble(Double::doubleValue)
                .sum();
    }

    /**
     * Remove/deactivate a Plaid item (unlink bank)
     */
    @Transactional
    public void removeItem(String itemId, String email) throws IOException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        PlaidItem plaidItem = plaidItemRepository.findByItemId(itemId)
                .orElseThrow(() -> new RuntimeException("Plaid item not found: " + itemId));

        // Defense in depth: even though identity is from the JWT, double-check
        // that the item being removed actually belongs to the authenticated user.
        if (!plaidItem.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized: Item does not belong to user");
        }

        // Remove item from Plaid
        ItemRemoveRequest request = new ItemRemoveRequest()
                .clientId(plaidConfig.getClientId())
                .secret(plaidConfig.getSecret())
                .accessToken(plaidItem.getAccessToken());

        Response<ItemRemoveResponse> response = plaidClient
                .itemRemove(request)
                .execute();

        if (response.isSuccessful()) {
            // Mark as inactive in database
            plaidItem.setActive(false);
            plaidItemRepository.save(plaidItem);
        } else {
            throw new RuntimeException("Failed to remove item from Plaid: " + 
                    (response.errorBody() != null ? response.errorBody().string() : "Unknown error"));
        }
    }

    /**
     * Fetch transactions for one Plaid item (institution connection) within the
     * given date range. Handles Plaid pagination automatically — keeps requesting
     * the next page until all transactions are collected.
     *
     * Plaid amount sign convention (preserved in the DTO):
     *   amount > 0 → money leaving the account  (debit / expense)
     *   amount < 0 → money entering the account (credit / income)
     *
     * Pending transactions (not yet posted) are included. TransactionService can
     * filter them out if the product requires only posted transactions.
     */
    public List<PlaidTransactionDto> getTransactionsForItem(PlaidItem plaidItem,
                                                             LocalDate startDate,
                                                             LocalDate endDate) throws IOException {
        List<PlaidTransactionDto> allTransactions = new ArrayList<>();
        int offset = 0;
        int total = Integer.MAX_VALUE;

        while (allTransactions.size() < total) {
            TransactionsGetRequestOptions options = new TransactionsGetRequestOptions()
                    .count(500)
                    .offset(offset);

            TransactionsGetRequest request = new TransactionsGetRequest()
                    .clientId(plaidConfig.getClientId())
                    .secret(plaidConfig.getSecret())
                    .accessToken(plaidItem.getAccessToken())
                    .startDate(startDate)
                    .endDate(endDate)
                    .options(options);

            Response<TransactionsGetResponse> response = plaidClient
                    .transactionsGet(request)
                    .execute();

            if (!response.isSuccessful() || response.body() == null) {
                throw new RuntimeException("Failed to get transactions: " +
                        (response.errorBody() != null ? response.errorBody().string() : "Unknown error"));
            }

            TransactionsGetResponse body = response.body();
            Integer rawTotal = body.getTotalTransactions();
            total = rawTotal != null ? rawTotal : 0;

            List<Transaction> page = body.getTransactions();
            if (page == null || page.isEmpty()) break; // safety guard

            for (Transaction txn : page) {
                PlaidTransactionDto dto = new PlaidTransactionDto();
                dto.setTransactionId(txn.getTransactionId());
                dto.setAccountId(txn.getAccountId());
                dto.setAmount(txn.getAmount());
                dto.setName(txn.getName());
                dto.setCategories(txn.getCategory());
                dto.setDate(txn.getDate());
                dto.setPending(Boolean.TRUE.equals(txn.getPending()));
                allTransactions.add(dto);
            }

            offset += page.size();
        }

        return allTransactions;
    }

    /**
     * Plaid deprecated the legacy `category` list in favour of `personal_finance_category`.
     * Try the new field first; fall back to the old list so we work across both API versions.
     */
    private List<String> resolveCategories(Transaction txn) {
        // Try new field first (current Plaid sandbox)
        if (txn.getPersonalFinanceCategory() != null) {
            String primary = txn.getPersonalFinanceCategory().getPrimary();
            if (primary != null && !primary.isBlank()) {
                return List.of(primary);
            }
        }
        // Fall back to deprecated category list
        List<String> legacy = txn.getCategory();
        if (legacy != null && !legacy.isEmpty()) {
            return legacy;
        }
        return null;
    }

    /**
     * Get all linked institutions for the authenticated user.
     */
    public List<PlaidItem> getLinkedInstitutionsForEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));
        return plaidItemRepository.findByUserAndIsActiveTrue(user);
    }
}
