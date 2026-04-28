package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.TransferRequestDto;
import com.GroupSix.SingleWallet.dto.TransferResponseDto;
import com.GroupSix.SingleWallet.dto.TransactionResponseDto;
import com.GroupSix.SingleWallet.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TransactionController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(authentication.getName()).thenReturn("test@example.com");
    }

    @Test
    void syncTransactions_Success_Returns200AndCount() throws Exception {
        when(transactionService.syncTransactionsForEmail("test@example.com")).thenReturn(7);

        ResponseEntity<Map<String, Object>> response = controller.syncTransactions(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(7, response.getBody().get("syncedTransactions"));
        assertEquals("Transactions synced successfully", response.getBody().get("message"));
    }

    @Test
    void getTransactions_Success_ReturnsTransactions() {
        TransactionResponseDto txn = new TransactionResponseDto();
        txn.setId(1L);
        txn.setDescription("Coffee");
        txn.setAmount(4.50);
        txn.setTransactionDate(LocalDate.of(2026, 4, 27));
        txn.setType("debit");

        when(transactionService.getStoredTransactionsForEmail("test@example.com"))
                .thenReturn(List.of(txn));

        ResponseEntity<Map<String, Object>> response = controller.getTransactions(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().get("totalTransactions"));
        assertTrue(response.getBody().containsKey("transactions"));
    }

    @Test
    void getTransactionsByAccount_Error_Returns500() {
        when(transactionService.getStoredTransactionsForAccount("test@example.com", "acc_123"))
                .thenThrow(new RuntimeException("Unauthorized"));

        ResponseEntity<Map<String, Object>> response =
                controller.getTransactionsByAccount("acc_123", authentication);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to fetch transactions for account", response.getBody().get("error"));
        assertEquals("Unauthorized", response.getBody().get("message"));
    }

    @Test
    void transferBetweenAccounts_Success_Returns200WithTransferPayload() {
        TransferRequestDto request = new TransferRequestDto();
        request.setFromPlaidAccountId("acc_from");
        request.setToPlaidAccountId("acc_to");
        request.setAmount(100.0);
        request.setNote("Rent split");

        TransferResponseDto transferResponse = new TransferResponseDto();
        transferResponse.setMessage("Transfer completed");
        transferResponse.setFromPlaidAccountId("acc_from");
        transferResponse.setToPlaidAccountId("acc_to");
        transferResponse.setAmount(100.0);
        transferResponse.setFromBalance(900.0);
        transferResponse.setToBalance(600.0);

        when(transactionService.transferBetweenAccounts(
                "test@example.com", "acc_from", "acc_to", 100.0, "Rent split"))
                .thenReturn(transferResponse);

        ResponseEntity<Map<String, Object>> response =
                controller.transferBetweenAccounts(request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Transfer completed", response.getBody().get("message"));
        assertSame(transferResponse, response.getBody().get("transfer"));
    }

    @Test
    void transferBetweenAccounts_ServiceThrows_Returns400() {
        TransferRequestDto request = new TransferRequestDto();
        request.setFromPlaidAccountId("acc_from");
        request.setToPlaidAccountId("acc_to");
        request.setAmount(1000.0);

        when(transactionService.transferBetweenAccounts(
                "test@example.com", "acc_from", "acc_to", 1000.0, null))
                .thenThrow(new RuntimeException("Insufficient funds in source account"));

        ResponseEntity<Map<String, Object>> response =
                controller.transferBetweenAccounts(request, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Transfer failed", response.getBody().get("error"));
        assertEquals("Insufficient funds in source account", response.getBody().get("message"));
    }
}

