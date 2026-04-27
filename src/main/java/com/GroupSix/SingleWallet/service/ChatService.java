/*  Author: Leon Altamirano
    Date: 4/20/2026
    Description: Service layer for the SingleWallet AI chat feature. Builds the
    Gemini prompt (system guardrails + recent conversation history + new user
    message), calls the Gemini API via RestTemplate, parses the response, and
    persists both the user message and the assistant reply to chat_messages so
    the conversation is multi-turn aware across requests.
 */

package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.model.ChatMessage;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.ChatMessageRepository;
import com.GroupSix.SingleWallet.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String geminiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    // Guardrail prompt — keeps the assistant focused on SingleWallet financial data
    // and prevents it from acting as a certified financial advisor.
    private final String systemPrompt = "You are a helpful financial assistant for the SingleWallet app. "
            + "You help users understand their spending, account balance, and transactions. "
            + "Keep responses concise and friendly. "
            + "Only reference the financial data provided to you in the context. "
            + "Do not make up transaction data. "
            + "If you do not have enough information to answer a question, let the user know. "
            + "Do not provide specific investment advice or recommend particular financial products. "
            + "You are not a certified financial advisor.";

    public ChatService(ChatMessageRepository chatMessageRepository, UserRepository userRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
    }

    /**
     * Called by POST /api/chat/send. Loads the user's recent chat history,
     * sends it plus the new message to Gemini, and returns the AI reply.
     * Both the user message and the AI reply are persisted to chat_messages.
     */
    @Transactional
    public String processMessage(String email, String message) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        // Load the last 20 messages for prompt context. Reversed so the model sees
        // them oldest-first.
        List<ChatMessage> recent = chatMessageRepository.findTop20ByUserOrderByCreatedAtDesc(user);
        Collections.reverse(recent);

        StringBuilder history = new StringBuilder();
        for (ChatMessage m : recent) {
            String label = "assistant".equals(m.getRole()) ? "Assistant" : "User";
            history.append(label).append(": ").append(m.getContent()).append("\n");
        }

        String fullPrompt = systemPrompt + "\n\n" + history + "User: " + message;

        // Save the user message before the Gemini call so it survives a network failure.
        chatMessageRepository.save(new ChatMessage(user, "user", message));

        try {
            Map<String, Object> textPart = Map.of("text", fullPrompt);
            Map<String, Object> content = Map.of("parts", List.of(textPart));
            Map<String, Object> requestMap = Map.of("contents", List.of(content));

            String requestBody = objectMapper.writeValueAsString(requestMap);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // Gemini auths via ?key=<apiKey> query param, not a header.
            String url = geminiUrl + "?key=" + apiKey;
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            String reply = extractResponse(response.getBody());
            chatMessageRepository.save(new ChatMessage(user, "assistant", reply));
            return reply;
        } catch (Exception e) {
            return "Error processing message: " + e.getMessage();
        }
    }

    private String extractResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            return root.path("candidates")
                       .path(0)
                       .path("content")
                       .path("parts")
                       .path(0)
                       .path("text")
                       .asText("Sorry, I could not generate a response.");
        } catch (Exception e) {
            return "Error parsing AI response: " + e.getMessage();
        }
    }

    /**
     * Called by GET /api/chat/history. Returns every chat message for the
     * authenticated user, oldest first. Frontend renders this as the chat log.
     */
    @Transactional(readOnly = true)
    public List<ChatMessage> getChatHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));
        return chatMessageRepository.findByUserOrderByCreatedAtAsc(user);
    }

    /**
     * Called by DELETE /api/chat/history. Wipes the authenticated user's chat
     * log — used by the "Clear Conversation" button in the frontend.
     */
    @Transactional
    public void clearChatHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));
        chatMessageRepository.deleteByUser(user);
    }
}
