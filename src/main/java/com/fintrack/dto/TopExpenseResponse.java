package com.fintrack.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TopExpenseResponse {

    private Long id;
    private BigDecimal amount;
    private String description;
    private String categoryName;
    private LocalDateTime transactionDate;

    public TopExpenseResponse(
            Long id,
            BigDecimal amount,
            String description,
            String categoryName,
            LocalDateTime transactionDate) {

        this.id = id;
        this.amount = amount;
        this.description = description;
        this.categoryName = categoryName;
        this.transactionDate = transactionDate;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
}