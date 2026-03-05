package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.WellsFargoAcccountDto;

/**
 * Service class for handling Wells Fargo account operations.
 * Author: Jose Balderas-Soto
 */
public class WellsFargoAccountService {
    private String accountNumber;  //String containing the account number of the Wells Fargo account
    private double balance; //double containing the balance of the Wells Fargo account

    public WellsFargoAccountService() {

    }

    public WellsFargoAccountService(WellsFargoAcccountDto wellsFargoAcccountDto) {
        this.accountNumber = wellsFargoAcccountDto.getAccountNumber();
        this.balance = wellsFargoAcccountDto.getBalance();
    }

    public void validateAccount() {
        // Placeholder for account validation logic
    }





}
