package com.GroupSix.SingleWallet.dto;

/**
 * DTO for Plaid public token exchange request
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
public class PlaidPublicTokenRequest {
    
    private String publicToken;
    private String username;
    private String institutionId;
    private String institutionName;
    
    public PlaidPublicTokenRequest() {
    }

    public PlaidPublicTokenRequest(String publicToken, String username, String institutionId, String institutionName) {
        this.publicToken = publicToken;
        this.username = username;
        this.institutionId = institutionId;
        this.institutionName = institutionName;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public void setInstitutionId(String institutionId) {
        this.institutionId = institutionId;
    }

    public String getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(String institutionName) {
        this.institutionName = institutionName;
    }
}
