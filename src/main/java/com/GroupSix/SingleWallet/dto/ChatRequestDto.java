/*  Author: Leon Altamirano
    Date: 4/20/2026
    Description: Data Transfer Object (DTO) used to deserialize incoming chat requests
    from the frontend. It carries the raw user-typed message that the ChatController
    will forward to the ChatService for processing by the AI assistant.
 */

package com.GroupSix.SingleWallet.dto;

public class ChatRequestDto {

    // The message text submitted by the user in the chat UI
    private String message;

    // No-arg constructor required by Jackson for JSON deserialization
    public ChatRequestDto() {
    }

    // Convenience constructor primarily used in unit tests
    public ChatRequestDto(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
