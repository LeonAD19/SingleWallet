package com.GroupSix.SingleWallet.dto;

import com.GroupSix.SingleWallet.model.RecurringTransfer;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RecurringTransferResponseDto {

    private Long id;
    private String fromPlaidAccountId;
    private String toPlaidAccountId;
    private Double amount;
    private String frequency;
    private LocalDate startDate;
    private String note;
    private String status;
    private LocalDateTime createdAt;

    public static RecurringTransferResponseDto from(RecurringTransfer entity) {
        RecurringTransferResponseDto dto = new RecurringTransferResponseDto();
        dto.id = entity.getId();
        dto.fromPlaidAccountId = entity.getFromPlaidAccountId();
        dto.toPlaidAccountId = entity.getToPlaidAccountId();
        dto.amount = entity.getAmount();
        dto.frequency = entity.getFrequency();
        dto.startDate = entity.getStartDate();
        dto.note = entity.getNote();
        dto.status = entity.getStatus();
        dto.createdAt = entity.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public String getFromPlaidAccountId() { return fromPlaidAccountId; }
    public String getToPlaidAccountId() { return toPlaidAccountId; }
    public Double getAmount() { return amount; }
    public String getFrequency() { return frequency; }
    public LocalDate getStartDate() { return startDate; }
    public String getNote() { return note; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
