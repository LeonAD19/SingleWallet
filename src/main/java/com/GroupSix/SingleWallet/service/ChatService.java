/*  Author: Leon Altamirano
    Date: 4/20/2026
    Description: Service layer responsible for the AI chat feature of SingleWallet.
    It builds a guarded system prompt, forwards user messages to the Google Gemini API
    via RestTemplate, parses the JSON response, and returns the assistant's reply to
    the ChatController. The Gemini API key and endpoint URL are injected from the
    application properties so credentials are not hard-coded. Chat history persistence
    is stubbed out here and will be implemented in Story 18.
 */

package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.model.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


// @Service: Marks this class as a Spring-managed service bean so it can be injected into controllers
@Service
public class ChatService {
    // Gemini API key loaded from application properties (gemini.api.key) — kept out of source control
    @Value("${gemini.api.key}")
    private String apiKey;

    // Gemini API endpoint URL loaded from application properties (gemini.api.url)
    @Value("${gemini.api.url}")
    private String geminiUrl;

    // RestTemplate is used to send HTTP requests to the Gemini API
    private final RestTemplate restTemplate;
    // ObjectMapper is used to serialize request bodies and parse the Gemini JSON response
    private final ObjectMapper objectMapper;

    // System prompt that constrains the assistant's behavior: keeps it focused on SingleWallet
    // financial data, prevents fabricated transactions, and ensures it does not act as a
    // certified financial advisor. Changes here directly affect the assistant's tone and scope.
    private final String systemPrompt = "You are a helpful financial assistant for the SingleWallet app. "
            + "You help users understand their spending, account balance, and transactions. "
            + "Keep responses concise and friendly. "
            + "Only reference the financial data provided to you in the context. "
            + "Do not make up transaction data. "
            + "If you do not have enough information to answer a question, let the user know. "
            + "Do not provide specific investment advice or recommend particular financial products. "
            + "You are not a certified financial advisor.";

    // Default constructor initializes the HTTP client and JSON mapper used for Gemini calls
    public ChatService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    // Builds the Gemini request, sends it, and returns the assistant's reply.
    // userId will be used in Story 18 to pull per-user context and persist the exchange.
    public String processMessage(String userId, String message) {
        // Prepend the system prompt so the assistant is always primed with the SingleWallet guardrails
        String fullPrompt = systemPrompt + "\n\nUser: " + message;

        try {
                // Assemble the nested JSON structure Gemini expects: { contents: [ { parts: [ { text } ] } ] }
                Map<String, Object> textPart = Map.of("text", fullPrompt);
                Map<String, Object> content = Map.of("parts", List.of(textPart));
                Map<String, Object> requestMap = Map.of("contents", List.of(content));

                String requestBody = objectMapper.writeValueAsString(requestMap);

                // Gemini requires a JSON content type on the POST body
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

                // API key is passed as a query parameter per Gemini's auth scheme
                String url = geminiUrl + "?key=" + apiKey;

                ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

                return extractResponse(response.getBody());
            } catch (Exception e) {
                // Any networking or serialization failure is returned as a user-friendly string
                return "Error processing message: " + e.getMessage();
            }
        }

    // Navigates Gemini's response JSON and extracts the first candidate's text content.
    // Falls back to a default message if the expected path is missing.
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

    // Returns the user's stored chat history. Currently returns an empty list;
    // real persistence will be wired up in Story 18.
    public List<ChatMessage> getChatHistory(String userId) {
        // Placeholder for Story 18
        return new ArrayList<>();
    }

    // Clears the user's stored chat history. No-op until Story 18 adds persistence.
    public void clearChatHistory(String userId) {
        // Placeholder for Story 18
    }
}
