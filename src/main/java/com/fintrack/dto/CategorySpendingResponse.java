package com.fintrack.dto;

import java.math.BigDecimal;

public class CategorySpendingResponse {

    private String categoryName;
    private BigDecimal amount;

    public CategorySpendingResponse(
            String categoryName,
            BigDecimal amount) {

        this.categoryName = categoryName;
        this.amount = amount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}