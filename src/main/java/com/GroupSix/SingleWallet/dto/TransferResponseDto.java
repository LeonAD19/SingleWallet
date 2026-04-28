package com.GroupSix.SingleWallet.dto;

public class TransferResponseDto {

    private String message;
    private String fromPlaidAccountId;
    private String toPlaidAccountId;
    private Double amount;
    private Double fromBalance;
    private Double toBalance;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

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

    public Double getFromBalance() {
        return fromBalance;
    }

    public void setFromBalance(Double fromBalance) {
        this.fromBalance = fromBalance;
    }

    public Double getToBalance() {
        return toBalance;
    }

    public void setToBalance(Double toBalance) {
        this.toBalance = toBalance;
    }
}
