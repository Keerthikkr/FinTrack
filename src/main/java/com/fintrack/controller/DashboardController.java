package com.fintrack.controller;

import com.fintrack.dto.CategoryExpenseResponse;
import com.fintrack.dto.DashboardSummaryResponse;
import com.fintrack.dto.MonthlySummaryResponse;
import com.fintrack.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    // =========================================================
    // DASHBOARD SUMMARY
    // =========================================================

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary(
            Authentication authentication) {

        DashboardSummaryResponse response =
                dashboardService.getSummary(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // EXPENSES BY CATEGORY
    // =========================================================

    @GetMapping("/expenses-by-category")
    public ResponseEntity<List<CategoryExpenseResponse>>
    getExpensesByCategory(
            Authentication authentication) {

        return ResponseEntity.ok(
                dashboardService.getExpensesByCategory(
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
                dashboardService.getMonthlySummary(
                        authentication.getName()
                )
        );
    }
}