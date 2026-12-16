package com.fintrack.controller;

import com.fintrack.dto.BudgetResponse;
import com.fintrack.dto.CreateBudgetRequest;
import com.fintrack.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(
            BudgetService budgetService) {

        this.budgetService = budgetService;
    }

    @PostMapping
    public ResponseEntity<BudgetResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateBudgetRequest request) {

        BudgetResponse response =
                budgetService.create(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<BudgetResponse>> getBudgets(
            Authentication authentication) {

        return ResponseEntity.ok(
                budgetService.getBudgets(
                        authentication.getName()
                )
        );
    }
}