/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: This class is a simple DTO that represents
    the payload for a login request. Carries the username and password from the request body
    into AuthController.java, along with their getters and setters.
 */

package com.GroupSix.SingleWallet.dto;

// LoginRequestDto serves a DTO for login requests containing username and password fields.
public class LoginRequestDto {
    private String username;
    private String password;

    public LoginRequestDto() {}
    
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
