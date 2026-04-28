/*  Author: Leon Altamirano
    Date: 4/7/2026
    Description: Service that fetches transactions from Plaid /transactions/get
    and persists them in the transactions table. Calls PlaidService (which owns
    all Plaid SDK imports) to get PlaidTransactionDto objects, then maps each
    one to a Transaction entity and upserts it using plaid_transaction_id as the
    dedup key — syncing the same date range twice is fully idempotent.

    Identity is always the authenticated user's email (from JWT principal).
    A user can only ever sync and read their OWN transactions.

    Sync order: bank_accounts must be populated first (via BankAccountsService)
    because we match each Plaid transaction to a Bank_Accounts row by
    plaid_account_id. Transactions whose account_id has no matching row are
    skipped gracefully.
 */
package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.PlaidTransactionDto;
import com.GroupSix.SingleWallet.dto.TransferResponseDto;
import com.GroupSix.SingleWallet.dto.TransactionResponseDto;
import com.GroupSix.SingleWallet.model.Bank_Accounts;
import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.model.Transaction;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.BankAccountsRepository;
import com.GroupSix.SingleWallet.repository.PlaidItemRepository;
import com.GroupSix.SingleWallet.repository.TransactionRepository;
import com.GroupSix.SingleWallet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final BankAccountsRepository bankAccountsRepository;
    private final PlaidItemRepository plaidItemRepository;
    private final UserRepository userRepository;
    private final PlaidService plaidService;

    public TransactionService(TransactionRepository transactionRepository,
                              BankAccountsRepository bankAccountsRepository,
                              PlaidItemRepository plaidItemRepository,
                              UserRepository userRepository,
                              PlaidService plaidService) {
        this.transactionRepository = transactionRepository;
        this.bankAccountsRepository = bankAccountsRepository;
        this.plaidItemRepository = plaidItemRepository;
        this.userRepository = userRepository;
        this.plaidService = plaidService;
    }

    /**
     * Sync 90 days of transactions for every linked institution belonging to the
     * authenticated user. Caller passes the email from the JWT principal so a
     * logged-in user can only ever sync their own transactions.
     *
     * @return total number of transaction rows inserted or updated
     */
    @Transactional
    public int syncTransactionsForEmail(String email) throws IOException {
        log.info("Syncing transactions for email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        List<PlaidItem> items = plaidItemRepository.findByUserAndIsActiveTrue(user);
        int count = 0;
        for (PlaidItem item : items) {
            count += syncTransactionsForItem(item);
        }
        log.info("Total transactions synced for email {}: {}", email, count);
        return count;
    }

    /**
     * Fetch and upsert transactions for one Plaid item (one bank connection).
     * Uses a 90-day window ending today. Returns the number of rows saved.
     */
    @Transactional
    public int syncTransactionsForItem(PlaidItem plaidItem) throws IOException {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(90);

        List<PlaidTransactionDto> plaidTxns =
                plaidService.getTransactionsForItem(plaidItem, startDate, endDate);

        int count = 0;
        for (PlaidTransactionDto dto : plaidTxns) {
            Optional<Bank_Accounts> account =
                    bankAccountsRepository.findByPlaidAccountId(dto.getAccountId());

            // Skip if the bank_accounts table hasn't been synced yet for this account.
            // Resolution: call POST /api/bank-accounts/sync before /api/transactions/sync.
            if (account.isEmpty()) continue;

            upsertTransaction(plaidItem.getUser(), account.get(), dto);
            count++;
        }
        return count;
    }

    /**
     * Insert a new row or update amount/description/category on an existing one.
     * plaid_transaction_id is the dedup key (globally unique per Plaid).
     */
    private Transaction upsertTransaction(User user, Bank_Accounts bankAccount,
                                          PlaidTransactionDto dto) {
        Optional<Transaction> existing =
                transactionRepository.findByPlaidTransactionId(dto.getTransactionId());

        Transaction txn = existing.orElseGet(Transaction::new);
        txn.setUser(user);
        txn.setBankAccount(bankAccount);
        txn.setPlaidTransactionId(dto.getTransactionId());
        txn.setAmount(dto.getAmount());
        txn.setDescription(dto.getName());
        txn.setCategory(primaryCategory(dto));
        txn.setTransactionDate(dto.getDate());
        // Plaid: positive amount = money out = debit; negative = money in = credit
        txn.setType(dto.getAmount() != null && dto.getAmount() >= 0 ? "debit" : "credit");
        return transactionRepository.save(txn);
    }

    /**
     * Plaid returns categories as a hierarchy list, e.g.
     * ["Food and Drink", "Restaurants"]. We store the most-general first element
     * as the primary category for easy filtering.
     */
    private String primaryCategory(PlaidTransactionDto dto) {
        if (dto.getCategories() == null || dto.getCategories().isEmpty()) return null;
        return dto.getCategories().get(0);
    }

    /**
     * Read stored transactions for the authenticated user (no Plaid call).
     * @Transactional keeps the Hibernate session open while we map lazy
     * bankAccount → plaidItem inside TransactionResponseDto.from().
     */
    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getStoredTransactionsForEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        List<TransactionResponseDto> result = new ArrayList<>();
        for (Transaction txn : transactionRepository.findByUserOrderByTransactionDateDesc(user)) {
            result.add(TransactionResponseDto.from(txn));
        }
        return result;
    }

    /**
     * Read stored transactions for one bank account belonging to the authenticated
     * user. Validates ownership before returning data — a user cannot read another
     * user's account transactions even if they know the plaidAccountId.
     */
    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getStoredTransactionsForAccount(String email,
                                                                         String plaidAccountId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        Bank_Accounts account = bankAccountsRepository.findByPlaidAccountId(plaidAccountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + plaidAccountId));

        // Ownership check — prevents a logged-in user from reading another user's transactions
        if (!account.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized: account does not belong to user");
        }

        List<TransactionResponseDto> result = new ArrayList<>();
        for (Transaction txn : transactionRepository.findByBankAccountOrderByTransactionDateDesc(account)) {
            result.add(TransactionResponseDto.from(txn));
        }
        return result;
    }

    /**
     * Create an internal transfer between two of the authenticated user's linked
     * accounts. Persists the balance updates plus two transaction rows:
     * - debit on source account (positive amount)
     * - credit on destination account (negative amount)
     */
    @Transactional
    public TransferResponseDto transferBetweenAccounts(String email,
                                                       String fromPlaidAccountId,
                                                       String toPlaidAccountId,
                                                       Double amount,
                                                       String note) {
        if (fromPlaidAccountId == null || toPlaidAccountId == null) {
            throw new RuntimeException("Both source and destination accounts are required");
        }
        if (fromPlaidAccountId.equals(toPlaidAccountId)) {
            throw new RuntimeException("Source and destination accounts must be different");
        }
        if (amount == null || amount <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        Bank_Accounts fromAccount = bankAccountsRepository.findByPlaidAccountId(fromPlaidAccountId)
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        Bank_Accounts toAccount = bankAccountsRepository.findByPlaidAccountId(toPlaidAccountId)
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (!fromAccount.getUser().getId().equals(user.getId())
                || !toAccount.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized: account does not belong to user");
        }

        double fromBalance = fromAccount.getBalance() != null ? fromAccount.getBalance() : 0.0;
        double toBalance = toAccount.getBalance() != null ? toAccount.getBalance() : 0.0;

        if (fromBalance < amount) {
            throw new RuntimeException("Insufficient funds in source account");
        }

        fromAccount.setBalance(fromBalance - amount);
        toAccount.setBalance(toBalance + amount);
        bankAccountsRepository.save(fromAccount);
        bankAccountsRepository.save(toAccount);

        String detail = note != null && !note.trim().isEmpty()
                ? "Internal transfer: " + note.trim()
                : "Internal transfer";

        Transaction debitTxn = new Transaction();
        debitTxn.setUser(user);
        debitTxn.setBankAccount(fromAccount);
        debitTxn.setPlaidTransactionId("manual-transfer-debit-" + UUID.randomUUID());
        debitTxn.setAmount(amount);
        debitTxn.setDescription(detail);
        debitTxn.setCategory("Transfer");
        debitTxn.setTransactionDate(LocalDate.now());
        debitTxn.setType("debit");
        transactionRepository.save(debitTxn);

        Transaction creditTxn = new Transaction();
        creditTxn.setUser(user);
        creditTxn.setBankAccount(toAccount);
        creditTxn.setPlaidTransactionId("manual-transfer-credit-" + UUID.randomUUID());
        creditTxn.setAmount(-amount);
        creditTxn.setDescription(detail);
        creditTxn.setCategory("Transfer");
        creditTxn.setTransactionDate(LocalDate.now());
        creditTxn.setType("credit");
        transactionRepository.save(creditTxn);

        TransferResponseDto response = new TransferResponseDto();
        response.setMessage("Transfer completed");
        response.setFromPlaidAccountId(fromPlaidAccountId);
        response.setToPlaidAccountId(toPlaidAccountId);
        response.setAmount(amount);
        response.setFromBalance(fromAccount.getBalance());
        response.setToBalance(toAccount.getBalance());
        return response;
    }
}
