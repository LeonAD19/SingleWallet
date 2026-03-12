package com.GroupSix.SingleWallet.dto;

import java.util.List;

/**
 * Data Transfer Object for User Account.
 * Contains user information and associated bank accounts.
 */
public class UserAccountDto {
    
    private String username; //String containing the username of the user
    private String email; //String containing the email of the user
    private List<BankAccountDto> bankAccounts; //List of bank accounts associated with the user
    
    /**
     * Default constructor for UserAccountDto
     */
    public UserAccountDto() {

    }

    /**
     * Retrieve the username of the user
     * @return String representing the username of the user
     */
    public String getUsername() {
        return username;
    }

    /**
     * Set the username of the user
     * @param username String representing the username of the user
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Retrieve the email of the user
     * @return String representing the email of the user
     */
    public String getEmail() {
        return email;
    }

    /**
     * Set the email of the user
     * @param email String representing the email of the user
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Retrieve the list of bank accounts associated with the user
     * @return List of BankAccountDto objects
     */
    public List<BankAccountDto> getBankAccounts() {
        return bankAccounts;
    }

    /**
     * Set the list of bank accounts associated with the user
     * @param bankAccounts List of BankAccountDto objects
     */
    public void setBankAccounts(List<BankAccountDto> bankAccounts) {
        this.bankAccounts = bankAccounts;
    }

}
