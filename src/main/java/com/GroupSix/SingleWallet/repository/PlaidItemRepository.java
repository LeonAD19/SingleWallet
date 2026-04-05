package com.GroupSix.SingleWallet.repository;

import com.GroupSix.SingleWallet.model.PlaidItem;
import com.GroupSix.SingleWallet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for PlaidItem entities
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
@Repository
public interface PlaidItemRepository extends JpaRepository<PlaidItem, Long> {
    
    List<PlaidItem> findByUserAndIsActiveTrue(User user);
    
    List<PlaidItem> findByUser(User user);
    
    Optional<PlaidItem> findByItemId(String itemId);
    
    Optional<PlaidItem> findByAccessToken(String accessToken);
    
    boolean existsByItemId(String itemId);
}
