package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import com.GroupSix.SingleWallet.service.BankAggregatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Test class for WalletAggregatorController
 * Tests all endpoints with various scenarios including success, failure, and edge cases
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/13/2026
 */
class WalletAggregatorControllerTest {

    @Mock
    private BankAggregatorService bankAggregatorService;

    @InjectMocks
    private WalletAggregatorController controller;

    private BankAccountDto wellsFargoAccount;
    private BankAccountDto chaseAccount;
    private BankAccountDto boaAccount;
    private Map<String, List<BankAccountDto>> accountsByBank;
    private List<BankAccountDto> flatAccountsList;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Create test accounts
        wellsFargoAccount = new BankAccountDto();
        wellsFargoAccount.setAccountNumber("WF100123456789");
        wellsFargoAccount.setBankName("Wells Fargo");
        wellsFargoAccount.setBalance(5000.00);

        chaseAccount = new BankAccountDto();
        chaseAccount.setAccountNumber("CH200987654321");
        chaseAccount.setBankName("Chase");
        chaseAccount.setBalance(10000.00);

        boaAccount = new BankAccountDto();
        boaAccount.setAccountNumber("BOA300111222333");
        boaAccount.setBankName("Bank of America");
        boaAccount.setBalance(7500.00);

        // Create grouped accounts
        accountsByBank = new HashMap<>();
        accountsByBank.put("Wells Fargo", List.of(wellsFargoAccount));
        accountsByBank.put("Chase", List.of(chaseAccount));
        accountsByBank.put("Bank of America", List.of(boaAccount));

        // Create flat list
        flatAccountsList = Arrays.asList(wellsFargoAccount, chaseAccount, boaAccount);
    }

    // ==================== GET /api/wallet/user/{username} Tests ====================

    @Test
    void getUserWallet_WithAccounts_ReturnsGroupedAccountsAndSummary() {
        // Arrange
        String username = "john_doe";
        when(bankAggregatorService.getAllAccountsByUsername(username)).thenReturn(accountsByBank);
        when(bankAggregatorService.getTotalBalance(username)).thenReturn(22500.00);
        when(bankAggregatorService.getAccountCountsByBank(username))
                .thenReturn(Map.of("Wells Fargo", 1, "Chase", 1, "Bank of America", 1));
        when(bankAggregatorService.getBalancesByBank(username))
                .thenReturn(Map.of("Wells Fargo", 5000.00, "Chase", 10000.00, "Bank of America", 7500.00));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserWallet(username);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(username, response.getBody().get("username"));
        assertTrue(response.getBody().containsKey("accounts"));
        assertTrue(response.getBody().containsKey("summary"));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) response.getBody().get("summary");
        assertEquals(22500.00, summary.get("totalBalance"));
        assertEquals(3, summary.get("totalAccounts"));

        verify(bankAggregatorService).getAllAccountsByUsername(username);
        verify(bankAggregatorService).getTotalBalance(username);
        verify(bankAggregatorService).getAccountCountsByBank(username);
        verify(bankAggregatorService).getBalancesByBank(username);
    }

    @Test
    void getUserWallet_NoAccounts_Returns404() {
        // Arrange
        String username = "no_accounts_user";
        when(bankAggregatorService.getAllAccountsByUsername(username)).thenReturn(new HashMap<>());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserWallet(username);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(username, response.getBody().get("username"));
        assertEquals("No accounts found", response.getBody().get("message"));

        verify(bankAggregatorService).getAllAccountsByUsername(username);
        verify(bankAggregatorService, never()).getTotalBalance(anyString());
    }

    @Test
    void getUserWallet_ServiceThrowsException_Returns500() {
        // Arrange
        String username = "error_user";
        when(bankAggregatorService.getAllAccountsByUsername(username))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserWallet(username);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());

        verify(bankAggregatorService).getAllAccountsByUsername(username);
    }

    // ==================== GET /api/wallet/user/{username}/flat Tests ====================

    @Test
    void getUserAccountsFlat_WithAccounts_ReturnsFlatList() {
        // Arrange
        String username = "john_doe";
        when(bankAggregatorService.getAllAccountsFlat(username)).thenReturn(flatAccountsList);
        when(bankAggregatorService.getTotalBalance(username)).thenReturn(22500.00);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserAccountsFlat(username);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(username, response.getBody().get("username"));
        assertEquals(3, response.getBody().get("totalAccounts"));
        assertEquals(22500.00, response.getBody().get("totalBalance"));
        
        @SuppressWarnings("unchecked")
        List<BankAccountDto> accounts = (List<BankAccountDto>) response.getBody().get("accounts");
        assertEquals(3, accounts.size());

        verify(bankAggregatorService).getAllAccountsFlat(username);
        verify(bankAggregatorService).getTotalBalance(username);
    }

    @Test
    void getUserAccountsFlat_NoAccounts_Returns404() {
        // Arrange
        String username = "no_accounts_user";
        when(bankAggregatorService.getAllAccountsFlat(username)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserAccountsFlat(username);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());

        verify(bankAggregatorService).getAllAccountsFlat(username);
        verify(bankAggregatorService, never()).getTotalBalance(anyString());
    }

    @Test
    void getUserAccountsFlat_ServiceThrowsException_Returns500() {
        // Arrange
        String username = "error_user";
        when(bankAggregatorService.getAllAccountsFlat(username))
                .thenThrow(new RuntimeException("Service unavailable"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserAccountsFlat(username);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(bankAggregatorService).getAllAccountsFlat(username);
    }

    // ==================== GET /api/wallet/user/{username}/summary Tests ====================

    @Test
    void getUserSummary_WithAccounts_ReturnsSummaryStats() {
        // Arrange
        String username = "john_doe";
        Map<String, Integer> accountCounts = Map.of(
                "Wells Fargo", 1,
                "Chase", 1,
                "Bank of America", 1
        );
        Map<String, Double> balancesByBank = Map.of(
                "Wells Fargo", 5000.00,
                "Chase", 10000.00,
                "Bank of America", 7500.00
        );

        when(bankAggregatorService.getTotalBalance(username)).thenReturn(22500.00);
        when(bankAggregatorService.getAccountCountsByBank(username)).thenReturn(accountCounts);
        when(bankAggregatorService.getBalancesByBank(username)).thenReturn(balancesByBank);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserSummary(username);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(username, response.getBody().get("username"));
        assertEquals(22500.00, response.getBody().get("totalBalance"));
        assertEquals(3, response.getBody().get("totalAccounts"));

        verify(bankAggregatorService).getTotalBalance(username);
        verify(bankAggregatorService).getAccountCountsByBank(username);
        verify(bankAggregatorService).getBalancesByBank(username);
    }

    @Test
    void getUserSummary_NoAccounts_Returns404() {
        // Arrange
        String username = "no_accounts_user";
        when(bankAggregatorService.getTotalBalance(username)).thenReturn(0.0);
        when(bankAggregatorService.getAccountCountsByBank(username)).thenReturn(new HashMap<>());
        when(bankAggregatorService.getBalancesByBank(username)).thenReturn(new HashMap<>());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserSummary(username);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(bankAggregatorService).getTotalBalance(username);
        verify(bankAggregatorService).getAccountCountsByBank(username);
    }

    @Test
    void getUserSummary_ServiceThrowsException_Returns500() {
        // Arrange
        String username = "error_user";
        when(bankAggregatorService.getTotalBalance(username))
                .thenThrow(new RuntimeException("Database connection failed"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserSummary(username);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(bankAggregatorService).getTotalBalance(username);
    }

    // ==================== GET /api/wallet/account/{accountNumber} Tests ====================

    @Test
    void findAccount_AccountFound_ReturnsAccountDetails() {
        // Arrange
        String accountNumber = "WF100123456789";
        Map<String, Object> accountResult = new HashMap<>();
        accountResult.put("account", wellsFargoAccount);
        accountResult.put("bankName", "Wells Fargo");

        when(bankAggregatorService.findAccountAcrossBanks(accountNumber)).thenReturn(accountResult);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.findAccount(accountNumber);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Wells Fargo", response.getBody().get("bankName"));

        verify(bankAggregatorService).findAccountAcrossBanks(accountNumber);
    }

    @Test
    void findAccount_AccountNotFound_Returns404() {
        // Arrange
        String accountNumber = "INVALID123456789";
        when(bankAggregatorService.findAccountAcrossBanks(accountNumber)).thenReturn(null);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.findAccount(accountNumber);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Account not found", response.getBody().get("error"));
        assertEquals(accountNumber, response.getBody().get("accountNumber"));

        verify(bankAggregatorService).findAccountAcrossBanks(accountNumber);
    }

    @Test
    void findAccount_ServiceThrowsException_Returns500() {
        // Arrange
        String accountNumber = "ERROR123456789";
        when(bankAggregatorService.findAccountAcrossBanks(accountNumber))
                .thenThrow(new RuntimeException("Search failed"));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.findAccount(accountNumber);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(bankAggregatorService).findAccountAcrossBanks(accountNumber);
    }

    // ==================== POST /api/wallet/reset-all Tests ====================

    @Test
    void resetAllBanks_Success_ReturnsConfirmationMessage() {
        // Arrange
        doNothing().when(bankAggregatorService).resetAllBanks();

        // Act
        ResponseEntity<Map<String, String>> response = controller.resetAllBanks();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("All bank data reset successfully", response.getBody().get("message"));
        assertEquals("Wells Fargo, Chase, Bank of America", response.getBody().get("banks"));

        verify(bankAggregatorService).resetAllBanks();
    }

    @Test
    void resetAllBanks_ServiceThrowsException_Returns500() {
        // Arrange
        doThrow(new RuntimeException("Reset operation failed"))
                .when(bankAggregatorService).resetAllBanks();

        // Act
        ResponseEntity<Map<String, String>> response = controller.resetAllBanks();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(bankAggregatorService).resetAllBanks();
    }

    // ==================== Edge Case Tests ====================

    @Test
    void getUserWallet_WithSpecialCharactersInUsername_HandlesCorrectly() {
        // Arrange
        String username = "user.name_123";
        when(bankAggregatorService.getAllAccountsByUsername(username)).thenReturn(new HashMap<>());

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserWallet(username);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(username, response.getBody().get("username"));

        verify(bankAggregatorService).getAllAccountsByUsername(username);
    }

    @Test
    void findAccount_WithSpecialCharactersInAccountNumber_HandlesCorrectly() {
        // Arrange
        String accountNumber = "WF-100-123";
        when(bankAggregatorService.findAccountAcrossBanks(accountNumber)).thenReturn(null);

        // Act
        ResponseEntity<Map<String, Object>> response = controller.findAccount(accountNumber);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(accountNumber, response.getBody().get("accountNumber"));

        verify(bankAggregatorService).findAccountAcrossBanks(accountNumber);
    }

    @Test
    void getUserWallet_WithSingleBank_ReturnsSingleBankData() {
        // Arrange
        String username = "single_bank_user";
        Map<String, List<BankAccountDto>> singleBankAccounts = new HashMap<>();
        singleBankAccounts.put("Wells Fargo", List.of(wellsFargoAccount));

        when(bankAggregatorService.getAllAccountsByUsername(username)).thenReturn(singleBankAccounts);
        when(bankAggregatorService.getTotalBalance(username)).thenReturn(5000.00);
        when(bankAggregatorService.getAccountCountsByBank(username))
                .thenReturn(Map.of("Wells Fargo", 1));
        when(bankAggregatorService.getBalancesByBank(username))
                .thenReturn(Map.of("Wells Fargo", 5000.00));

        // Act
        ResponseEntity<Map<String, Object>> response = controller.getUserWallet(username);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) response.getBody().get("summary");
        assertEquals(1, summary.get("totalAccounts"));
        assertEquals(5000.00, summary.get("totalBalance"));

        verify(bankAggregatorService).getAllAccountsByUsername(username);
    }
}
