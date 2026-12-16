package com.fintrack.dto;

import java.math.BigDecimal;

public class TransferResponse {

    private String message;
    private BigDecimal amount;
    private Long sourceAccountId;
    private Long destinationAccountId;
    private String transferReference;

    public TransferResponse(
            String message,
            BigDecimal amount,
            Long sourceAccountId,
            Long destinationAccountId,
            String transferReference) {

        this.message = message;
        this.amount = amount;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.transferReference = transferReference;
    }

    public String getMessage() {
        return message;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Long getSourceAccountId() {
        return sourceAccountId;
    }

    public String getTransferReference() {
        return transferReference;
    }

    public Long getDestinationAccountId() {
        return destinationAccountId;
    }
}