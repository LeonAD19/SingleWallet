/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: This class is a simple DTO that represents the payload for a registration request.
    It contains three fields: username, email, and password, along with their getters and setters.
    This class is used to receive the registration details from the client when they attempt to register a new account.
 */

package com.GroupSix.SingleWallet.dto;

public class RegisterRequestDto {
    private String username;
    private String fullName;
    private String email;
    private String password;
    private String phone;

    public RegisterRequestDto() {}

    public void setUsername(String username) { this.username = username; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getPhone() { return phone; }
}
