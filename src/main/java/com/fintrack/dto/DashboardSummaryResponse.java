package com.fintrack.dto;

import java.math.BigDecimal;

public class DashboardSummaryResponse {

    private BigDecimal totalBalance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private long totalTransactions;

    public DashboardSummaryResponse(
            BigDecimal totalBalance,
            BigDecimal totalIncome,
            BigDecimal totalExpense,
            long totalTransactions) {

        this.totalBalance = totalBalance;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.totalTransactions = totalTransactions;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }
}