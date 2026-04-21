/*  Author: Leon Altamirano
    Date: 4/20/2026
    Description: Data Transfer Object (DTO) used to serialize chat responses returned
    from the ChatController to the frontend. It contains the assistant's reply text
    along with a timestamp indicating when the response was produced.
 */

package com.GroupSix.SingleWallet.dto;

public class ChatResponseDto {

    // The assistant's reply (or an error message) destined for the chat UI
    private String response;
    // ISO-formatted timestamp indicating when this response was generated on the server
    private String timestamp;

    // No-arg constructor required by Jackson for JSON serialization/deserialization
    public ChatResponseDto() {
    }

    public ChatResponseDto(String response, String timestamp) {
        this.response = response;
        this.timestamp = timestamp;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

}
