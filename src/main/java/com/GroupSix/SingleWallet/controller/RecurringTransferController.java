package com.GroupSix.SingleWallet.controller;

import com.GroupSix.SingleWallet.dto.RecurringTransferRequestDto;
import com.GroupSix.SingleWallet.dto.RecurringTransferResponseDto;
import com.GroupSix.SingleWallet.service.RecurringTransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recurring-transfers")
public class RecurringTransferController {

    private final RecurringTransferService recurringTransferService;

    public RecurringTransferController(RecurringTransferService recurringTransferService) {
        this.recurringTransferService = recurringTransferService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRecurringTransfer(
            @Valid @RequestBody RecurringTransferRequestDto request,
            Authentication auth) {
        try {
            String email = auth.getName();
            RecurringTransferResponseDto transfer = recurringTransferService.createRecurringTransfer(email, request);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Recurring transfer created");
            response.put("recurringTransfer", transfer);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to create recurring transfer");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getRecurringTransfers(Authentication auth) {
        try {
            String email = auth.getName();
            List<RecurringTransferResponseDto> transfers = recurringTransferService.getRecurringTransfers(email);

            Map<String, Object> response = new HashMap<>();
            response.put("recurringTransfers", transfers);
            response.put("totalRecurringTransfers", transfers.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch recurring transfers");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
