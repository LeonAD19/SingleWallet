/*  Author: Leon Altamirano
    Date: 4/27/2026
    Description: Repository for ChatMessage. All queries are scoped by User so a
    logged-in user can only ever read or delete their own chat messages.
 */
package com.GroupSix.SingleWallet.repository;

import com.GroupSix.SingleWallet.model.ChatMessage;
import com.GroupSix.SingleWallet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByUserOrderByCreatedAtAsc(User user);

    // Most recent N first; service reverses to chronological before sending to Gemini.
    List<ChatMessage> findTop20ByUserOrderByCreatedAtDesc(User user);

    // Caller must be @Transactional — Spring Data requirement for derived deletes.
    void deleteByUser(User user);
}
