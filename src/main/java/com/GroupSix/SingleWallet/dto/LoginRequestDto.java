/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: This class is a simple DTO that represents
    the payload for a login request. Carries the email and password from the request body
    into AuthController.java, along with their getters and setters.
 */

package com.GroupSix.SingleWallet.dto;

// LoginRequestDto serves a DTO for login requests containing email and password fields.
public class LoginRequestDto {
    private String email;
    private String password;

    public LoginRequestDto() {}
    
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
