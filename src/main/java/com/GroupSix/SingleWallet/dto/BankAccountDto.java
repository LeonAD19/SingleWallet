package com.GroupSix.SingleWallet.dto;

/**
 * Data Transfer Object for Bank Account.
 * Can represent accounts from any bank (Wells Fargo, Chase, Bank of America, etc.)
 * Author: Jose Balderas-Soto
 */
public class BankAccountDto {

    private String accountNumber;  //String containing the account number
    private double balance; //double containing the balance
    private String bankName; //String containing the bank name (e.g., "Wells Fargo", "Chase", "Bank of America")

    /**
     * Default constructor for BankAccountDto
     */
    public BankAccountDto() {

    }

    /**
     * Retrieve the account number
     * @return String representing the account number
     */
    public String getAccountNumber() {
        return accountNumber;
    }

    /**
     * Retrieve the balance
     * @return double representing the balance
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Retrieve the bank name
     * @return String representing the bank name (for UI logo display)
     */
    public String getBankName() {
        return bankName;
    }

    /**
     * Set the account number
     * @param accountNumber String representing the account number
     */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    /**
     * Set the balance
     * @param balance double representing the balance
     */
    public void setBalance(double balance) {
        this.balance = balance;
    }

    /**
     * Set the bank name
     * @param bankName String representing the bank name
     */
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

}
