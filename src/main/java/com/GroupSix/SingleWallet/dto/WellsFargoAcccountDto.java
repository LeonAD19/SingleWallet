package com.GroupSix.SingleWallet.dto;

/**
 * Data Transfer Object for Wells Fargo Account.
 * Author: Jose Balderas-Soto
 */
public class WellsFargoAcccountDto {

    private String accountNumber;  //String containing the account number of the Wells Fargo account
    private double balance; //double containing the balance of the Wells Fargo account

    /**
     * Default constructor for WellsFargoAccDto
     * @param None
     */
    public WellsFargoAcccountDto() {

    }

    /**
     * Retrieve the account number of the Wells Fargo account
     * @return String representing the account number of the Wells Fargo account
     */
    public String getAccountNumber() {
        return accountNumber;
    }

    /**
     * Retrieve the balance of the Wells Fargo account
     * @return double representing the balance of the Wells Fargo account
     */
    public double getBalance() {
        return balance;
    }



}
