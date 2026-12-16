package com.fintrack.service;

import com.fintrack.dto.CreateRecurringTransactionRequest;
import com.fintrack.dto.RecurringTransactionResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.Category;
import com.fintrack.entity.RecurringTransaction;
import com.fintrack.entity.TransactionType;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.RecurringTransactionRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class RecurringTransactionService {

    private final RecurringTransactionRepository recurringRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    public RecurringTransactionService(
            RecurringTransactionRepository recurringRepository,
            UserRepository userRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository) {

        this.recurringRepository = recurringRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    // =========================================================
    // CREATE RECURRING TRANSACTION
    // =========================================================

    @Transactional
    public RecurringTransactionResponse create(
            String email,
            CreateRecurringTransactionRequest request) {

        // -----------------------------------------------------
        // VALIDATE AMOUNT
        // -----------------------------------------------------

        if (request.getAmount() == null) {

            throw new BadRequestException(
                    "Amount is required"
            );
        }

        if (request.getAmount()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Amount must be greater than zero"
            );
        }

        // -----------------------------------------------------
        // VALIDATE ACCOUNT
        // -----------------------------------------------------

        if (request.getAccountId() == null) {

            throw new BadRequestException(
                    "Account is required"
            );
        }

        // -----------------------------------------------------
        // VALIDATE TRANSACTION TYPE
        // -----------------------------------------------------

        if (request.getType() == null) {

            throw new BadRequestException(
                    "Transaction type is required"
            );
        }

        // -----------------------------------------------------
        // RECURRING TRANSFERS NOT SUPPORTED
        // -----------------------------------------------------

        if (request.getType()
                == TransactionType.TRANSFER) {

            throw new BadRequestException(
                    "Recurring transfers are not supported"
            );
        }

        // -----------------------------------------------------
        // VALIDATE FREQUENCY
        // -----------------------------------------------------

        if (request.getFrequency() == null) {

            throw new BadRequestException(
                    "Frequency is required"
            );
        }

        // -----------------------------------------------------
        // VALIDATE NEXT EXECUTION DATE
        // -----------------------------------------------------

        if (request.getNextExecutionDate() == null) {

            throw new BadRequestException(
                    "Next execution date is required"
            );
        }

        if (request.getNextExecutionDate()
                .isBefore(LocalDate.now())) {

            throw new BadRequestException(
                    "Next execution date cannot be in the past"
            );
        }

        // -----------------------------------------------------
        // FIND USER
        // -----------------------------------------------------

        User user = getUser(email);

        // -----------------------------------------------------
        // FIND USER'S ACCOUNT
        // -----------------------------------------------------

        Account account =
                accountRepository
                        .findByIdAndUserId(
                                request.getAccountId(),
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Account not found"
                                ));

        // -----------------------------------------------------
        // FIND CATEGORY IF PROVIDED
        // -----------------------------------------------------

        Category category = null;

        if (request.getCategoryId() != null) {

            category =
                    categoryRepository
                            .findByIdAndUserId(
                                    request.getCategoryId(),
                                    user.getId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Category not found"
                                    ));

            // -------------------------------------------------
            // CATEGORY TYPE MUST MATCH TRANSACTION TYPE
            // -------------------------------------------------

            if (category.getType()
                    != request.getType()) {

                throw new BadRequestException(
                        "Category type must match transaction type"
                );
            }
        }

        // -----------------------------------------------------
        // CREATE RECURRING TRANSACTION
        // -----------------------------------------------------

        RecurringTransaction recurring =
                new RecurringTransaction();

        recurring.setAmount(
                request.getAmount()
        );

        recurring.setType(
                request.getType()
        );

        recurring.setDescription(
                request.getDescription()
        );

        recurring.setFrequency(
                request.getFrequency()
        );

        recurring.setNextExecutionDate(
                request.getNextExecutionDate()
        );

        recurring.setAccount(account);
        recurring.setCategory(category);
        recurring.setUser(user);
        recurring.setActive(true);

        RecurringTransaction saved =
                recurringRepository.save(recurring);

        return mapToResponse(saved);
    }

    // =========================================================
    // GET ALL RECURRING TRANSACTIONS
    // =========================================================

    public List<RecurringTransactionResponse> getAll(
            String email) {

        User user = getUser(email);

        return recurringRepository
                .findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // DEACTIVATE
    // =========================================================

    @Transactional
    public void deactivate(
            String email,
            Long id) {

        User user = getUser(email);

        RecurringTransaction recurring =
                recurringRepository
                        .findByIdAndUserId(
                                id,
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Recurring transaction not found"
                                ));

        if (!recurring.isActive()) {

            throw new BadRequestException(
                    "Recurring transaction is already inactive"
            );
        }

        recurring.setActive(false);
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

    // =========================================================
    // ENTITY → DTO
    // =========================================================

    private RecurringTransactionResponse mapToResponse(
            RecurringTransaction recurring) {

        return new RecurringTransactionResponse(
                recurring.getId(),
                recurring.getAmount(),
                recurring.getType(),
                recurring.getDescription(),
                recurring.getFrequency(),
                recurring.getNextExecutionDate(),
                recurring.isActive(),
                recurring.getAccount().getId(),
                recurring.getCategory() != null
                        ? recurring.getCategory().getId()
                        : null
        );
    }
}