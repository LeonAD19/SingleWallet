/*  Author: Leon Altamirano
    Date: 4/20/2026
    Description: Domain model representing a single chat message exchanged between a
    user and the AI assistant. Each record captures who sent the message (role), the
    user it belongs to, the content, a unique identifier, and the time the message
    was created. This model is used to persist and retrieve chat history in Story 18.
 */

package com.GroupSix.SingleWallet.model;

public class ChatMessage {

    // Unique identifier for this message (typically a UUID assigned at persistence time)
    private String id;
    // The id of the user that owns this message — used to scope history queries per user
    private String userId;
    // Either "user" or "assistant" depending on who produced this message
    private String role;
    // The raw text content of the message
    private String content;
    // ISO-formatted timestamp indicating when the message was created
    private String createdAt;

    // No-arg constructor required by serialization frameworks and the future data store layer
    public ChatMessage() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
