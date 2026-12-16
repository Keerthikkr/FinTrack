package com.fintrack.service;

import com.fintrack.dto.CategoryExpenseResponse;
import com.fintrack.dto.DashboardSummaryResponse;
import com.fintrack.dto.MonthlySummaryResponse;
import com.fintrack.entity.User;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public DashboardService(
            UserRepository userRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // =========================================================
    // DASHBOARD SUMMARY
    // =========================================================

    public DashboardSummaryResponse getSummary(
            String email) {

        User user = getUser(email);

        Long userId = user.getId();

        // Total balance across all user's accounts
        BigDecimal totalBalance =
                accountRepository.getTotalBalance(userId);

        // Total income from transactions
        BigDecimal totalIncome =
                transactionRepository.getTotalIncome(userId);

        // Total expenses from transactions
        BigDecimal totalExpense =
                transactionRepository.getTotalExpense(userId);

        // Total number of transactions
        long totalTransactions =
                transactionRepository.countByUserId(userId);

        return new DashboardSummaryResponse(
                totalBalance,
                totalIncome,
                totalExpense,
                totalTransactions
        );
    }

    // =========================================================
    // EXPENSES BY CATEGORY
    // =========================================================

    public List<CategoryExpenseResponse>
    getExpensesByCategory(String email) {

        User user = getUser(email);

        return transactionRepository
                .getExpensesByCategory(user.getId());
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