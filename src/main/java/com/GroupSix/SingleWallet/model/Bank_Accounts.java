/*  Author: Leon Altamirano
    Date: 4/6/2026
    Description: Entity representing an individual bank account (checking, savings, etc.)
    fetched from Plaid. Each bank_accounts row belongs to a User and a PlaidItem
    (institution connection), and is uniquely identified by its Plaid account id.
 */
package com.GroupSix.SingleWallet.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bank_accounts")
public class Bank_Accounts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plaid_item_id", nullable = false)
    private PlaidItem plaidItem;

    @Column(name = "plaid_account_id", nullable = false, unique = true)
    private String plaidAccountId;

    @Column(name = "account_name", nullable = false)
    private String accountName;

    @Column(length = 4)
    private String mask;

    @Column
    private Double balance;

    @Column(length = 3)
    private String currency;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Bank_Accounts() {}

    public Bank_Accounts(User user, PlaidItem plaidItem, String plaidAccountId,
                         String accountName, String mask, Double balance, String currency) {
        this.user = user;
        this.plaidItem = plaidItem;
        this.plaidAccountId = plaidAccountId;
        this.accountName = accountName;
        this.mask = mask;
        this.balance = balance;
        this.currency = currency;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public PlaidItem getPlaidItem() { return plaidItem; }
    public void setPlaidItem(PlaidItem plaidItem) { this.plaidItem = plaidItem; }

    public String getPlaidAccountId() { return plaidAccountId; }
    public void setPlaidAccountId(String plaidAccountId) { this.plaidAccountId = plaidAccountId; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getMask() { return mask; }
    public void setMask(String mask) { this.mask = mask; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
