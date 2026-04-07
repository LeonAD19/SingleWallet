/*  Author: Leon Altamirano
    Date: 4/7/2026
    Description: Entity for the transactions table. Each row is one financial
    transaction fetched from Plaid /transactions/get and belongs to a User and
    a Bank_Accounts row. plaid_transaction_id is Plaid's globally unique id and
    serves as the dedup key so syncing the same date range twice updates existing
    rows instead of inserting duplicates.

    Plaid amount sign convention (stored as-is so the frontend can render sign):
      amount > 0 → money leaving the account  (debit  / expense)
      amount < 0 → money entering the account (credit / income)
    The derived `type` column ("debit" / "credit") mirrors this for easy filtering.
 */
package com.GroupSix.SingleWallet.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private Bank_Accounts bankAccount;

    @Column(name = "plaid_transaction_id", nullable = false, unique = true)
    private String plaidTransactionId;

    @Column(nullable = false)
    private Double amount;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private String category;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    // "debit"  = money out (Plaid amount >= 0)
    // "credit" = money in  (Plaid amount <  0)
    @Column(length = 6)
    private String type;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Transaction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Bank_Accounts getBankAccount() { return bankAccount; }
    public void setBankAccount(Bank_Accounts bankAccount) { this.bankAccount = bankAccount; }

    public String getPlaidTransactionId() { return plaidTransactionId; }
    public void setPlaidTransactionId(String plaidTransactionId) { this.plaidTransactionId = plaidTransactionId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
