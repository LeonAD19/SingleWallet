/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: This class represents the User entity in the application. 
    It is annotated with @Entity to indicate that it is a JPA entity mapped to the "users" table in PostgreSQL.
    Stores each user's id, username, email, and bcrypt-hashed password, along with their corresponding getters and setters. 
 */

package com.GroupSix.SingleWallet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users") // Specifies the name of the database table
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //Long containing the unique identifier of the user

    @Column(nullable = false, unique = true)
    private String username; //String containing the username of the user

    @Column(unique = true, nullable = false)
    private String email; //String containing the email of the user

    @Column(nullable = false)
    private String password; //BCrypt-hashed password

    public User() {

    }

    /* Constructor for User that takes username, email, and password as parameters, 
    allowing for easy creation of User objects with these fields initialized
    */
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // Getters and setters for id, username, email, and password
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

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
