/*  Author: Leon Altamirano
    Date: 4/20/2026
    Description: This class is the controller for chat-related endpoints used by the
    SingleWallet in-app AI financial assistant. It exposes endpoints for sending a
    message to the assistant, retrieving a user's chat history, and clearing that
    history. The controller delegates the actual AI logic to the ChatService
    and uses the authenticated user's identity from Spring Security to scope requests
    on a per-user basis.
 */

package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.service.ChatService;
import com.GroupSix.SingleWallet.dto.ChatRequestDto;
import com.GroupSix.SingleWallet.dto.ChatResponseDto;
import com.GroupSix.SingleWallet.model.ChatMessage;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;


// @RestController: Marks this class as a REST controller so Spring will handle HTTP requests and return JSON responses
// @RequestMapping("/api/chat"): All endpoints in this controller are prefixed with /api/chat (e.g. /api/chat/send, /api/chat/history)
// @CrossOrigin(origins = "*"): Allows the frontend (running on a different origin) to call these endpoints during development
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    // ChatService is injected into the controller to handle the actual chat processing and history operations
    private final ChatService chatService;

    // Constructor-based dependency injection: Spring provides the ChatService bean at startup
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // POST /api/chat/send: Accepts a user message, forwards it to the AI assistant, and returns the assistant's reply
    @PostMapping("/send")
    public ResponseEntity<ChatResponseDto> sendMessage(@RequestBody ChatRequestDto request, Authentication authentication) {
        
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            log.warn("POST /api/chat/send - empty message rejected");
            return ResponseEntity.badRequest().body(
                new ChatResponseDto("Message cannot be empty",
                java.time.LocalDateTime.now().toString()));
}

        try {
            String userId = authentication.getName();
            log.info("POST /api/chat/send - user: {}", userId);
            String response = chatService.processMessage(userId, request.getMessage());
            String timestamp = java.time.LocalDateTime.now().toString();
            ChatResponseDto responseDto = new ChatResponseDto(response, timestamp);
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            log.error("Error processing chat message: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(new ChatResponseDto("Error processing message: " + e.getMessage(), java.time.LocalDateTime.now().toString()));
        }
    }

    // GET /api/chat/history: Returns the authenticated user's stored chat history
    @GetMapping("/history")
    public ResponseEntity<List<ChatMessage>> getChatHistory(Authentication authentication) {
        String userId = authentication.getName();
        log.info("GET /api/chat/history - user: {}", userId);
        try {
            List<ChatMessage> history = chatService.getChatHistory(userId);
            log.info("Returning {} chat messages for user: {}", history.size(), userId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            log.error("Failed to fetch chat history for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(500).body(List.of());
        }
    }

    // DELETE /api/chat/history: Clears the authenticated user's chat history
    @DeleteMapping("/history")
    public ResponseEntity<ChatResponseDto> clearChatHistory(Authentication authentication) {
        String userId = authentication.getName();
        log.info("DELETE /api/chat/history - user: {}", userId);
        try {
            chatService.clearChatHistory(userId);
            log.info("Chat history cleared for user: {}", userId);
            return ResponseEntity.ok(new ChatResponseDto("Chat history cleared successfully", java.time.LocalDateTime.now().toString()));
        } catch (Exception e) {
            log.error("Failed to clear chat history for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(500).body(new ChatResponseDto("Error clearing chat history: " + e.getMessage(), java.time.LocalDateTime.now().toString()));
        }
    }


}

