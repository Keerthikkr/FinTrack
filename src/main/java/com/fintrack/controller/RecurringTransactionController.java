package com.fintrack.controller;

import com.fintrack.dto.CreateRecurringTransactionRequest;
import com.fintrack.dto.RecurringTransactionResponse;
import com.fintrack.service.RecurringTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-transactions")
public class RecurringTransactionController {

    private final RecurringTransactionService service;

    public RecurringTransactionController(
            RecurringTransactionService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RecurringTransactionResponse> create(
            Authentication authentication,
            @Valid @RequestBody
            CreateRecurringTransactionRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        service.create(
                                authentication.getName(),
                                request
                        )
                );
    }

    @GetMapping
    public ResponseEntity<List<RecurringTransactionResponse>>
    getAll(Authentication authentication) {

        return ResponseEntity.ok(
                service.getAll(
                        authentication.getName()
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            Authentication authentication,
            @PathVariable Long id) {

        service.deactivate(
                authentication.getName(),
                id
        );

        return ResponseEntity.noContent().build();
    }
}