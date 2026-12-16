package com.fintrack.dto;

import java.math.BigDecimal;

public class CategoryExpenseResponse {

    private String category;
    private BigDecimal amount;

    public CategoryExpenseResponse(
            String category,
            BigDecimal amount) {

        this.category = category;
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}