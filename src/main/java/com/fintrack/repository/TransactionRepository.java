package com.fintrack.repository;

import com.fintrack.dto.CategoryExpenseResponse;
import com.fintrack.dto.CategorySpendingResponse;
import com.fintrack.dto.MonthlySummaryResponse;
import com.fintrack.dto.TopExpenseResponse;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // =========================================================
    // BASIC TRANSACTION QUERIES
    // =========================================================

    long countByUserId(Long userId);

    boolean existsByAccountId(Long accountId);


    Optional<Transaction> findByUserIdAndIdempotencyKey(
            Long userId,
            String idempotencyKey
    );


    // =========================================================
    // FILTERED TRANSACTIONS
    // =========================================================

    @Query("""
        SELECT t
        FROM Transaction t
        WHERE t.user.id = :userId

        AND (
            :type IS NULL
            OR t.type = :type
        )

        AND (
            :accountId IS NULL
            OR t.account.id = :accountId
        )

        AND (
            :categoryId IS NULL
            OR t.category.id = :categoryId
        )

        AND (
            :startDate IS NULL
            OR t.transactionDate >= :startDate
        )

        AND (
            :endDate IS NULL
            OR t.transactionDate < :endDate
        )
        """)
    Page<Transaction> findTransactionsWithFilters(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("accountId") Long accountId,
            @Param("categoryId") Long categoryId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );


    // =========================================================
    // CATEGORY SPENDING
    // =========================================================

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.category.id = :categoryId
        AND t.type =
            com.fintrack.entity.TransactionType.EXPENSE
        AND t.transactionDate >= :start
        AND t.transactionDate < :end
        """)
    BigDecimal calculateCategorySpending(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );


    // =========================================================
    // TOTAL INCOME
    // =========================================================

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type =
            com.fintrack.entity.TransactionType.INCOME
        """)
    BigDecimal calculateTotalIncome(
            @Param("userId") Long userId
    );


    // =========================================================
    // TOTAL EXPENSES
    // =========================================================

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type =
            com.fintrack.entity.TransactionType.EXPENSE
        """)
    BigDecimal calculateTotalExpenses(
            @Param("userId") Long userId
    );


    // =========================================================
    // CATEGORY SPENDING
    // =========================================================

    @Query("""
        SELECT new com.fintrack.dto.CategorySpendingResponse(
            c.name,
            SUM(t.amount)
        )
        FROM Transaction t
        JOIN t.category c
        WHERE t.user.id = :userId
        AND t.type =
            com.fintrack.entity.TransactionType.EXPENSE
        GROUP BY c.name
        ORDER BY SUM(t.amount) DESC
        """)
    List<CategorySpendingResponse> getCategorySpending(
            @Param("userId") Long userId
    );


    // =========================================================
    // MONTHLY SUMMARY
    // =========================================================

    @Query("""
        SELECT new com.fintrack.dto.MonthlySummaryResponse(
            YEAR(t.transactionDate),
            MONTH(t.transactionDate),

            SUM(
                CASE
                    WHEN t.type =
                        com.fintrack.entity.TransactionType.INCOME
                    THEN t.amount
                    ELSE 0
                END
            ),

            SUM(
                CASE
                    WHEN t.type =
                        com.fintrack.entity.TransactionType.EXPENSE
                    THEN t.amount
                    ELSE 0
                END
            )
        )

        FROM Transaction t

        WHERE t.user.id = :userId

        GROUP BY
            YEAR(t.transactionDate),
            MONTH(t.transactionDate)

        ORDER BY
            YEAR(t.transactionDate),
            MONTH(t.transactionDate)
        """)
    List<MonthlySummaryResponse> getMonthlySummary(
            @Param("userId") Long userId
    );


    // =========================================================
    // TOP EXPENSES
    // =========================================================

    @Query("""
        SELECT new com.fintrack.dto.TopExpenseResponse(
            t.id,
            t.amount,
            t.description,
            c.name,
            t.transactionDate
        )
        FROM Transaction t
        LEFT JOIN t.category c
        WHERE t.user.id = :userId
        AND t.type =
            com.fintrack.entity.TransactionType.EXPENSE
        ORDER BY t.amount DESC
        """)
    List<TopExpenseResponse> getTopExpenses(
            @Param("userId") Long userId
    );


    // =========================================================
    // DASHBOARD TOTAL INCOME
    // =========================================================

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type =
            com.fintrack.entity.TransactionType.INCOME
        """)
    BigDecimal getTotalIncome(
            @Param("userId") Long userId
    );


    // =========================================================
    // DASHBOARD TOTAL EXPENSE
    // =========================================================

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type =
            com.fintrack.entity.TransactionType.EXPENSE
        """)
    BigDecimal getTotalExpense(
            @Param("userId") Long userId
    );


    // =========================================================
    // EXPENSES BY CATEGORY
    // =========================================================

    @Query("""
        SELECT new com.fintrack.dto.CategoryExpenseResponse(
            t.category.name,
            SUM(t.amount)
        )
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type =
            com.fintrack.entity.TransactionType.EXPENSE
        AND t.category IS NOT NULL
        GROUP BY t.category.name
        ORDER BY SUM(t.amount) DESC
        """)
    List<CategoryExpenseResponse> getExpensesByCategory(
            @Param("userId") Long userId
    );
}