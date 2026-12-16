package com.fintrack.service;

import com.fintrack.dto.CategorySpendingResponse;
import com.fintrack.dto.FinancialSummaryResponse;
import com.fintrack.dto.MonthlySummaryResponse;
import com.fintrack.dto.TopExpenseResponse;
import com.fintrack.entity.User;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AnalyticsService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public AnalyticsService(
            TransactionRepository transactionRepository,
            UserRepository userRepository) {

        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // FINANCIAL SUMMARY
    // =========================================================

    public FinancialSummaryResponse getSummary(
            String email) {

        User user = getUser(email);

        Long userId = user.getId();

        BigDecimal income =
                transactionRepository
                        .calculateTotalIncome(userId);

        BigDecimal expenses =
                transactionRepository
                        .calculateTotalExpenses(userId);

        BigDecimal netBalance =
                income.subtract(expenses);

        long transactionCount =
                transactionRepository
                        .countByUserId(userId);

        return new FinancialSummaryResponse(
                income,
                expenses,
                netBalance,
                transactionCount
        );
    }

    // =========================================================
    // CATEGORY SPENDING
    // =========================================================

    public List<CategorySpendingResponse>
    getCategorySpending(String email) {

        User user = getUser(email);

        return transactionRepository
                .getCategorySpending(user.getId());
    }

    // =========================================================
    // MONTHLY SUMMARY
    // =========================================================

    public List<MonthlySummaryResponse>
    getMonthlySummary(String email) {

        User user = getUser(email);

        return transactionRepository
                .getMonthlySummary(user.getId());
    }

    // =========================================================
    // TOP 5 EXPENSES
    // =========================================================

    public List<TopExpenseResponse>
    getTopExpenses(String email) {

        User user = getUser(email);

        return transactionRepository
                .getTopExpenses(user.getId())
                .stream()
                .limit(5)
                .toList();
    }

    // =========================================================
    // FIND USER
    // =========================================================

    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));
    }
}