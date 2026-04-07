/*  Author: Leon Altamirano
    Date: 3/9/2026
    Description: Repository for User database operations. Extends JpaRepository
    for built-in CRUD methods, it includes custom methods to find a user by email and
    to check for custom queries for login and duplicate checks.
 */
package com.GroupSix.SingleWallet.repository;

import com.GroupSix.SingleWallet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Method to find a user by their email address
    Optional<User> findByEmail(String email);
  
    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameIgnoreCase(String username);

    // Method to check if a user with the given email already exists
    boolean existsByEmail(String email);
    
    // Method to check if a user with the given username already exists
    boolean existsByUsername(String username);
  
    boolean existsByUsernameIgnoreCase(String username);

    // Method to find a user by their username
    Optional<User> findByUsername(String username);
}
