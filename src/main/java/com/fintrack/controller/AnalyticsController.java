package com.fintrack.controller;

import com.fintrack.dto.CategorySpendingResponse;
import com.fintrack.dto.FinancialSummaryResponse;
import com.fintrack.dto.MonthlySummaryResponse;
import com.fintrack.dto.TopExpenseResponse;
import com.fintrack.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(
            AnalyticsService analyticsService) {

        this.analyticsService = analyticsService;
    }

    // =========================================================
    // FINANCIAL SUMMARY
    // =========================================================

    @GetMapping("/summary")
    public ResponseEntity<FinancialSummaryResponse>
    getSummary(
            Authentication authentication) {

        return ResponseEntity.ok(
                analyticsService.getSummary(
                        authentication.getName()
                )
        );
    }

    // =========================================================
    // CATEGORY SPENDING
    // =========================================================

    @GetMapping("/categories")
    public ResponseEntity<List<CategorySpendingResponse>>
    getCategorySpending(
            Authentication authentication) {

        return ResponseEntity.ok(
                analyticsService.getCategorySpending(
                        authentication.getName()
                )
        );
    }

    // =========================================================
    // MONTHLY SUMMARY
    // =========================================================

    @GetMapping("/monthly")
    public ResponseEntity<List<MonthlySummaryResponse>>
    getMonthlySummary(
            Authentication authentication) {

        return ResponseEntity.ok(
                analyticsService.getMonthlySummary(
                        authentication.getName()
                )
        );
    }

    // =========================================================
    // TOP EXPENSES
    // =========================================================

    @GetMapping("/top-expenses")
    public ResponseEntity<List<TopExpenseResponse>>
    getTopExpenses(
            Authentication authentication) {

        return ResponseEntity.ok(
                analyticsService.getTopExpenses(
                        authentication.getName()
                )
        );
    }
}