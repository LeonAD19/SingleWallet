/*  Author: Leon Altamirano
    Date: 4/7/2026
    Description: Repository for the transactions table. Provides lookups by user
    and by bank account, both ordered newest-first for dashboard display. The
    plaid_transaction_id unique-key methods power the upsert dedup logic in
    TransactionService so syncing the same date range twice is idempotent.
 */
package com.GroupSix.SingleWallet.repository;

import com.GroupSix.SingleWallet.model.Bank_Accounts;
import com.GroupSix.SingleWallet.model.Transaction;
import com.GroupSix.SingleWallet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /** All transactions for a user, newest first — used for the full dashboard view. */
    List<Transaction> findByUserOrderByTransactionDateDesc(User user);

    /** All transactions for a user within a date range, newest first. */
    List<Transaction> findByUserAndTransactionDateGreaterThanEqualOrderByTransactionDateDesc(User user, LocalDate cutoff);

    /** All transactions for one bank account, newest first — used for per-account drill-down. */
    List<Transaction> findByBankAccountOrderByTransactionDateDesc(Bank_Accounts bankAccount);

    /** Dedup check — find by Plaid's globally unique transaction id. */
    Optional<Transaction> findByPlaidTransactionId(String plaidTransactionId);

    /** Quick existence check used before deciding insert vs update. */
    boolean existsByPlaidTransactionId(String plaidTransactionId);
}
