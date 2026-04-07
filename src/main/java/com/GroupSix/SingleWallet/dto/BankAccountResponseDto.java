/*  Author: Leon Altamirano
    Date: 4/6/2026
    Description: Response DTO for the bank_accounts table. Returned by
    BankAccountsController so the API contract is decoupled from the JPA entity.
    institutionName is flattened from the related PlaidItem so the frontend can
    display "Chase - Plaid Checking" without a second request.
 */
package com.GroupSix.SingleWallet.dto;

import com.GroupSix.SingleWallet.model.Bank_Accounts;

import java.time.LocalDateTime;

public class BankAccountResponseDto {

    private Long id;
    private String plaidAccountId;
    private String accountName;
    private String mask;
    private Double balance;
    private String currency;
    private String institutionName;
    private LocalDateTime createdAt;

    public BankAccountResponseDto() {}

    /**
     * Build a response DTO from a Bank_Accounts entity. Pulls institutionName
     * from the related PlaidItem so the caller doesn't need to follow another
     * relationship.
     */
    public static BankAccountResponseDto from(Bank_Accounts account) {
        BankAccountResponseDto dto = new BankAccountResponseDto();
        dto.id = account.getId();
        dto.plaidAccountId = account.getPlaidAccountId();
        dto.accountName = account.getAccountName();
        dto.mask = account.getMask();
        dto.balance = account.getBalance();
        dto.currency = account.getCurrency();
        dto.institutionName = account.getPlaidItem() != null
                ? account.getPlaidItem().getInstitutionName()
                : null;
        dto.createdAt = account.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
