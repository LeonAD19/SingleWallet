package com.GroupSix.SingleWallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class RecurringTransferRequestDto {

    @NotBlank
    private String fromPlaidAccountId;

    @NotBlank
    private String toPlaidAccountId;

    @NotNull
    @DecimalMin(value = "0.01", inclusive = true)
    private Double amount;

    @NotBlank
    private String frequency;

    @NotNull
    private LocalDate startDate;

    private String note;

    public String getFromPlaidAccountId() {
        return fromPlaidAccountId;
    }

    public void setFromPlaidAccountId(String fromPlaidAccountId) {
        this.fromPlaidAccountId = fromPlaidAccountId;
    }

    public String getToPlaidAccountId() {
        return toPlaidAccountId;
    }

    public void setToPlaidAccountId(String toPlaidAccountId) {
        this.toPlaidAccountId = toPlaidAccountId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
