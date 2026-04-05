package com.GroupSix.SingleWallet.dto;

/**
 * DTO for Plaid Link Token creation request
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
public class PlaidLinkTokenRequest {
    
    private String username;
    
    public PlaidLinkTokenRequest() {
    }

    public PlaidLinkTokenRequest(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
