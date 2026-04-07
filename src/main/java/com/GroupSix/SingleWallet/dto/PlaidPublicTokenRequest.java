package com.GroupSix.SingleWallet.dto;

/**
 * DTO for Plaid public token exchange request. The user identity is derived
 * from the JWT principal in the controller, NOT a field on this DTO — that
 * prevents a logged-in user from spoofing another user's identity through
 * the request body.
 *
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
public class PlaidPublicTokenRequest {

    private String publicToken;
    private String institutionId;
    private String institutionName;

    public PlaidPublicTokenRequest() {
    }

    public PlaidPublicTokenRequest(String publicToken, String institutionId, String institutionName) {
        this.publicToken = publicToken;
        this.institutionId = institutionId;
        this.institutionName = institutionName;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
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
