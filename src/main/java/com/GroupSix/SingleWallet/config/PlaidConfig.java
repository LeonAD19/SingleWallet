package com.GroupSix.SingleWallet.config;

import com.plaid.client.ApiClient;
import com.plaid.client.request.PlaidApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;

/**
 * Plaid API Configuration
 * Configures the Plaid client for sandbox environment
 * 
 * Important: Set environment variables PLAID_CLIENT_ID and PLAID_SECRET
 * Or update application.properties with your Plaid credentials
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
@Configuration
public class PlaidConfig {

    @Value("${plaid.client-id}")
    private String clientId;

    @Value("${plaid.secret}")
    private String secret;

    @Value("${plaid.environment}")
    private String environment;

    @Bean
    public PlaidApi plaidClient() {
        HashMap<String, String> apiKeys = new HashMap<>();
        apiKeys.put("clientId", clientId);
        apiKeys.put("secret", secret);

        ApiClient apiClient = new ApiClient(apiKeys);
        
        // Set environment (sandbox, development, or production)
        switch (environment.toLowerCase()) {
            case "sandbox":
                apiClient.setPlaidAdapter(ApiClient.Sandbox);
                break;
            case "development":
                apiClient.setPlaidAdapter(ApiClient.Development);
                break;
            case "production":
                apiClient.setPlaidAdapter(ApiClient.Production);
                break;
            default:
                apiClient.setPlaidAdapter(ApiClient.Sandbox);
        }

        return apiClient.createService(PlaidApi.class);
    }

    public String getClientId() {
        return clientId;
    }

    public String getSecret() {
        return secret;
    }

    public String getEnvironment() {
        return environment;
    }
}
