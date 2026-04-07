/*  Author: Leon Altamirano
    Date: 4/7/2026
    Description: Response DTO for the transactions table. Returned by
    TransactionController so the API contract is decoupled from the JPA entity.
    accountName and institutionName are flattened from related entities so the
    frontend can render a complete transaction row without extra requests.
    Must be mapped inside a @Transactional context to avoid LazyInitializationException
    on the bankAccount → plaidItem lazy chain.
 */
package com.GroupSix.SingleWallet.dto;

import com.GroupSix.SingleWallet.model.Transaction;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionResponseDto {

    private Long id;
    private String plaidTransactionId;
    private Double amount;
    private String description;
    private String category;
    private LocalDate transactionDate;
    private String type;            // "credit" or "debit"
    private String accountName;     // flattened from bankAccount.accountName
    private String institutionName; // flattened from bankAccount.plaidItem.institutionName
    private LocalDateTime createdAt;

    public TransactionResponseDto() {}

    /**
     * Maps a Transaction entity to this DTO. Call this inside a @Transactional
     * method so that the bankAccount and plaidItem lazy proxies are still live.
     */
    public static TransactionResponseDto from(Transaction transaction) {
        TransactionResponseDto dto = new TransactionResponseDto();
        dto.id = transaction.getId();
        dto.plaidTransactionId = transaction.getPlaidTransactionId();
        dto.amount = transaction.getAmount();
        dto.description = transaction.getDescription();
        dto.category = transaction.getCategory();
        dto.transactionDate = transaction.getTransactionDate();
        dto.type = transaction.getType();
        dto.createdAt = transaction.getCreatedAt();

        if (transaction.getBankAccount() != null) {
            dto.accountName = transaction.getBankAccount().getAccountName();
            if (transaction.getBankAccount().getPlaidItem() != null) {
                dto.institutionName = transaction.getBankAccount().getPlaidItem().getInstitutionName();
            }
        }
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
