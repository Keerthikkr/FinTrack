package com.fintrack.dto;

import com.fintrack.entity.RecurrenceFrequency;
import com.fintrack.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecurringTransactionResponse {

    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private RecurrenceFrequency frequency;
    private LocalDate nextExecutionDate;
    private boolean active;
    private Long accountId;
    private Long categoryId;

    public RecurringTransactionResponse(
            Long id,
            BigDecimal amount,
            TransactionType type,
            String description,
            RecurrenceFrequency frequency,
            LocalDate nextExecutionDate,
            boolean active,
            Long accountId,
            Long categoryId) {

        this.id = id;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.frequency = frequency;
        this.nextExecutionDate = nextExecutionDate;
        this.active = active;
        this.accountId = accountId;
        this.categoryId = categoryId;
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

    public RecurrenceFrequency getFrequency() {
        return frequency;
    }

    public LocalDate getNextExecutionDate() {
        return nextExecutionDate;
    }

    public boolean isActive() {
        return active;
    }

    public Long getAccountId() {
        return accountId;
    }

    public Long getCategoryId() {
        return categoryId;
    }
}