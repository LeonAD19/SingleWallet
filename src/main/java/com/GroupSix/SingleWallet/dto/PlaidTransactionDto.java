/*  Author: Leon Altamirano
    Date: 4/7/2026
    Description: Intermediate DTO that PlaidService fills from the raw Plaid SDK
    Transaction object and passes to TransactionService. Keeps the Plaid SDK
    import confined to PlaidService so the rest of the codebase doesn't depend
    on the third-party model classes.
 */
package com.GroupSix.SingleWallet.dto;

import java.time.LocalDate;
import java.util.List;

public class PlaidTransactionDto {

    private String transactionId;   // Plaid's globally unique id (dedup key)
    private String accountId;       // Plaid account id — maps to bank_accounts.plaid_account_id
    private Double amount;          // positive = debit (out), negative = credit (in)
    private String name;            // merchant / description
    private List<String> categories; // e.g. ["Food and Drink", "Restaurants"]
    private LocalDate date;
    private boolean pending;        // true while the transaction hasn't posted yet

    public PlaidTransactionDto() {}

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public boolean isPending() { return pending; }
    public void setPending(boolean pending) { this.pending = pending; }
}
