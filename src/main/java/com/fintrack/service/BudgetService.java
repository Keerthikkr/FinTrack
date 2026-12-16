package com.fintrack.service;

import com.fintrack.dto.BudgetResponse;
import com.fintrack.dto.CreateBudgetRequest;
import com.fintrack.entity.Budget;
import com.fintrack.entity.Category;
import com.fintrack.entity.TransactionType;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository) {

        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    // =========================================================
    // CREATE BUDGET
    // =========================================================

    @Transactional
    public BudgetResponse create(
            String email,
            CreateBudgetRequest request) {

        // -----------------------------------------------------
        // VALIDATE AMOUNT
        // -----------------------------------------------------

        if (request.getAmount() == null) {

            throw new BadRequestException(
                    "Budget amount is required"
            );
        }

        if (request.getAmount()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Budget amount must be greater than zero"
            );
        }

        // -----------------------------------------------------
        // VALIDATE DATES
        // -----------------------------------------------------

        if (request.getStartDate() == null
                || request.getEndDate() == null) {

            throw new BadRequestException(
                    "Start date and end date are required"
            );
        }

        if (request.getEndDate()
                .isBefore(request.getStartDate())) {

            throw new BadRequestException(
                    "End date cannot be before start date"
            );
        }

        // -----------------------------------------------------
        // VALIDATE CATEGORY
        // -----------------------------------------------------

        if (request.getCategoryId() == null) {

            throw new BadRequestException(
                    "Category is required for a budget"
            );
        }

        // -----------------------------------------------------
        // FIND USER
        // -----------------------------------------------------

        User user = getUser(email);

        // -----------------------------------------------------
        // FIND USER'S CATEGORY
        // -----------------------------------------------------

        Category category =
                categoryRepository
                        .findByIdAndUserId(
                                request.getCategoryId(),
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"
                                ));

        // -----------------------------------------------------
        // CATEGORY MUST BE EXPENSE
        // -----------------------------------------------------

        if (category.getType()
                != TransactionType.EXPENSE) {

            throw new BadRequestException(
                    "Budget category must be an expense category"
            );
        }

        // -----------------------------------------------------
        // CREATE BUDGET
        // -----------------------------------------------------

        Budget budget = new Budget();

        budget.setAmount(
                request.getAmount()
        );

        budget.setStartDate(
                request.getStartDate()
        );

        budget.setEndDate(
                request.getEndDate()
        );

        budget.setCategory(category);
        budget.setUser(user);

        Budget saved =
                budgetRepository.save(budget);

        return buildResponse(saved);
    }

    // =========================================================
    // GET ALL USER BUDGETS
    // =========================================================

    public List<BudgetResponse> getBudgets(
            String email) {

        User user = getUser(email);

        return budgetRepository
                .findByUserId(user.getId())
                .stream()
                .map(this::buildResponse)
                .toList();
    }

    // =========================================================
    // BUILD RESPONSE
    // =========================================================

    private BudgetResponse buildResponse(
            Budget budget) {

        LocalDateTime start =
                budget.getStartDate()
                        .atStartOfDay();

        /*
         * Add one day to make the end date inclusive.
         *
         * Example:
         * start = 2026-08-01 00:00
         * end   = 2026-09-01 00:00
         *
         * This includes all transactions on August 31.
         */
        LocalDateTime end =
                budget.getEndDate()
                        .plusDays(1)
                        .atStartOfDay();

        BigDecimal spent =
                transactionRepository
                        .calculateCategorySpending(
                                budget.getUser().getId(),
                                budget.getCategory().getId(),
                                start,
                                end
                        );

        if (spent == null) {
            spent = BigDecimal.ZERO;
        }

        // -----------------------------------------------------
        // CALCULATE REMAINING
        // -----------------------------------------------------

        BigDecimal remaining =
                budget.getAmount()
                        .subtract(spent);

        // -----------------------------------------------------
        // CALCULATE UTILIZATION
        // -----------------------------------------------------

        double utilization = 0.0;

        if (budget.getAmount()
                .compareTo(BigDecimal.ZERO) > 0) {

            utilization =
                    spent
                            .divide(
                                    budget.getAmount(),
                                    4,
                                    RoundingMode.HALF_UP
                            )
                            .multiply(
                                    BigDecimal.valueOf(100)
                            )
                            .doubleValue();
        }

        // -----------------------------------------------------
        // BUILD RESPONSE
        // -----------------------------------------------------

        return new BudgetResponse(
                budget.getId(),
                budget.getAmount(),
                spent,
                remaining,
                utilization,
                budget.getStartDate(),
                budget.getEndDate(),
                budget.getCategory().getId(),
                budget.getCategory().getName()
        );
    }

    // =========================================================
    // FIND USER
    // =========================================================

    private User getUser(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));
    }
}