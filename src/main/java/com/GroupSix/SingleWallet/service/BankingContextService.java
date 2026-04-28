/*  Author: Leon Altamirano
    Date: 4/28/2026
    Description: Builds a plain-text summary of a user's banking data (accounts +
    last-30-days transactions) for injection into the AI chat prompt. Identity
    is taken from the JWT email so the data is always scoped to the caller.
 */
package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.model.Bank_Accounts;
import com.GroupSix.SingleWallet.model.Transaction;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.BankAccountsRepository;
import com.GroupSix.SingleWallet.repository.TransactionRepository;
import com.GroupSix.SingleWallet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class BankingContextService {

    private static final int DAYS_WINDOW = 30;
    private static final int MAX_TRANSACTIONS = 50;

    private final UserRepository userRepository;
    private final BankAccountsRepository bankAccountsRepository;
    private final TransactionRepository transactionRepository;

    public BankingContextService(UserRepository userRepository,
                                 BankAccountsRepository bankAccountsRepository,
                                 TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.bankAccountsRepository = bankAccountsRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public String buildContext(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        List<Bank_Accounts> accounts = bankAccountsRepository.findByUser(user);
        if (accounts.isEmpty()) {
            return "USER FINANCIAL CONTEXT:\nThis user has no linked bank accounts yet.";
        }

        StringBuilder ctx = new StringBuilder("USER FINANCIAL CONTEXT:\n\n");

        ctx.append("Linked Accounts (").append(accounts.size()).append("):\n");
        double total = 0.0;
        for (Bank_Accounts a : accounts) {
            double balance = a.getBalance() != null ? a.getBalance() : 0.0;
            total += balance;
            ctx.append("- ").append(a.getAccountName())
               .append(": $").append(String.format("%.2f", balance)).append("\n");
        }
        ctx.append("Total balance: $").append(String.format("%.2f", total)).append("\n\n");

        List<Transaction> txns = transactionRepository
                .findByUserAndTransactionDateGreaterThanEqualOrderByTransactionDateDesc(
                        user, LocalDate.now().minusDays(DAYS_WINDOW));

        if (txns.isEmpty()) {
            ctx.append("No transactions in the last ").append(DAYS_WINDOW).append(" days.\n");
        } else {
            int shown = Math.min(txns.size(), MAX_TRANSACTIONS);
            ctx.append("Recent transactions (last ").append(DAYS_WINDOW).append(" days):\n");
            for (int i = 0; i < shown; i++) {
                Transaction t = txns.get(i);
                // Plaid: positive amount = expense (money out), negative = income (money in).
                // Flip sign so the AI reads "-$45" as expense, "+$2000" as income.
                double amt = t.getAmount() != null ? t.getAmount() : 0.0;
                ctx.append("- ").append(t.getTransactionDate())
                   .append(" | ").append(amt >= 0 ? "-" : "+").append("$")
                   .append(String.format("%.2f", Math.abs(amt)))
                   .append(" | ").append(t.getDescription() != null ? t.getDescription() : "Unknown")
                   .append(" | ").append(t.getCategory() != null ? t.getCategory() : "Uncategorized")
                   .append("\n");
            }
        }

        ctx.append("\nUse this data for questions about specific balances or transactions. ")
        .append("For general financial reasoning, projections, or helpful tips, answer normally — ")
        .append("just don't invent specific transactions or bank information that isn't listed above.\n");


        return ctx.toString();
    }
}


