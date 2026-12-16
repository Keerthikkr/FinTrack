package com.fintrack.dto;

import com.fintrack.entity.TransactionType;
import com.fintrack.entity.TransferDirection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionResponse {

    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private LocalDateTime transactionDate;
    private Long accountId;
    private Long categoryId;
    private String reference;
    private String transferReference;
    private TransferDirection transferDirection;
    private Long counterpartyAccountId;

    public TransactionResponse(
            Long id,
            BigDecimal amount,
            TransactionType type,
            String description,
            LocalDateTime transactionDate,
            Long accountId,
            Long categoryId,
            String reference,
            String transferReference,
            TransferDirection transferDirection,
            Long counterpartyAccountId) {

        this.id = id;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.transactionDate = transactionDate;
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.reference = reference;
        this.transferReference = transferReference;
        this.transferDirection = transferDirection;
        this.counterpartyAccountId = counterpartyAccountId;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public Long getAccountId() {
        return accountId;
    }

    public String getReference() {
        return reference;
    }

    public String getTransferReference() {
        return transferReference;
    }

    public TransferDirection getTransferDirection() {
        return transferDirection;
    }

    public Long getCounterpartyAccountId() {
        return counterpartyAccountId;
    }

    public Long getCategoryId() {
        return categoryId;
    }
}