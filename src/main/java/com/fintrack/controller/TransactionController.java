package com.fintrack.controller;

import com.fintrack.dto.CreateTransactionRequest;
import com.fintrack.dto.TransactionResponse;
import com.fintrack.dto.TransferRequest;
import com.fintrack.dto.TransferResponse;
import com.fintrack.entity.TransactionType;
import com.fintrack.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService) {

        this.transactionService = transactionService;
    }

    // =========================================================
    // CREATE TRANSACTION
    // =========================================================

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            Authentication authentication,
            @Valid @RequestBody
            CreateTransactionRequest request) {

        TransactionResponse response =
                transactionService.create(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =========================================================
    // GET / FILTER TRANSACTIONS
    // =========================================================

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>>
    getTransactions(
            Authentication authentication,

            @RequestParam(required = false)
            TransactionType type,

            @RequestParam(required = false)
            Long accountId,

            @RequestParam(required = false)
            Long categoryId,

            @RequestParam(required = false)
            String startDate,

            @RequestParam(required = false)
            String endDate,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "transactionDate")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction) {

        // -----------------------------------------------------
        // VALIDATE PAGE
        // -----------------------------------------------------

        if (page < 0) {

            throw new IllegalArgumentException(
                    "Page must be greater than or equal to 0"
            );
        }

        // -----------------------------------------------------
        // VALIDATE SIZE
        // -----------------------------------------------------

        if (size < 1 || size > 100) {

            throw new IllegalArgumentException(
                    "Size must be between 1 and 100"
            );
        }

        // -----------------------------------------------------
        // VALIDATE SORT DIRECTION
        // -----------------------------------------------------

        Sort.Direction sortDirection;

        if ("asc".equalsIgnoreCase(direction)) {

            sortDirection = Sort.Direction.ASC;

        } else if ("desc".equalsIgnoreCase(direction)) {

            sortDirection = Sort.Direction.DESC;

        } else {

            throw new IllegalArgumentException(
                    "Direction must be asc or desc"
            );
        }

        // -----------------------------------------------------
        // VALIDATE SORT FIELD
        // -----------------------------------------------------

        if (!isAllowedSortField(sortBy)) {

            throw new IllegalArgumentException(
                    "Invalid sort field"
            );
        }

        // -----------------------------------------------------
        // CREATE PAGEABLE
        // -----------------------------------------------------

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by(
                                sortDirection,
                                sortBy
                        )
                );

        // -----------------------------------------------------
        // PARSE START DATE
        // -----------------------------------------------------

        LocalDateTime parsedStartDate =
                parseStartDate(startDate);

        // -----------------------------------------------------
        // PARSE END DATE
        // -----------------------------------------------------

        LocalDateTime parsedEndDate =
                parseEndDate(endDate);

        // -----------------------------------------------------
        // GET FILTERED TRANSACTIONS
        // -----------------------------------------------------

        return ResponseEntity.ok(
                transactionService
                        .getFilteredTransactions(
                                authentication.getName(),
                                type,
                                accountId,
                                categoryId,
                                parsedStartDate,
                                parsedEndDate,
                                pageable
                        )
        );
    }

    // =========================================================
    // TRANSFER
    // =========================================================

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(
            Authentication authentication,
            @Valid @RequestBody
            TransferRequest request) {

        TransferResponse response =
                transactionService.transfer(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // PARSE START DATE
    // =========================================================

    private LocalDateTime parseStartDate(
            String date) {

        if (date == null || date.isBlank()) {
            return null;
        }

        try {

            return LocalDate
                    .parse(date)
                    .atStartOfDay();

        } catch (DateTimeParseException exception) {

            throw new IllegalArgumentException(
                    "startDate must use format yyyy-MM-dd"
            );
        }
    }

    // =========================================================
    // PARSE END DATE
    // =========================================================

    private LocalDateTime parseEndDate(
            String date) {

        if (date == null || date.isBlank()) {
            return null;
        }

        try {

            /*
             * Example:
             *
             * 2026-08-31
             *
             * becomes:
             *
             * 2026-09-01T00:00:00
             *
             * Therefore the complete end date is included.
             */

            return LocalDate
                    .parse(date)
                    .plusDays(1)
                    .atStartOfDay();

        } catch (DateTimeParseException exception) {

            throw new IllegalArgumentException(
                    "endDate must use format yyyy-MM-dd"
            );
        }
    }

    // =========================================================
    // ALLOWED SORT FIELDS
    // =========================================================

    private boolean isAllowedSortField(
            String sortBy) {

        return "transactionDate".equals(sortBy)
                || "amount".equals(sortBy)
                || "description".equals(sortBy)
                || "id".equals(sortBy);
    }
}