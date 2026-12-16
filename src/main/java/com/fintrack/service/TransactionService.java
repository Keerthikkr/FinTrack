package com.fintrack.service;

import com.fintrack.dto.CreateTransactionRequest;
import com.fintrack.dto.TransactionResponse;
import com.fintrack.dto.TransferRequest;
import com.fintrack.dto.TransferResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.Budget;
import com.fintrack.entity.Category;
import com.fintrack.entity.NotificationType;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.TransactionType;
import com.fintrack.entity.TransferDirection;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.InsufficientBalanceException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;
    private final NotificationService notificationService;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository,
            BudgetRepository budgetRepository,
            NotificationService notificationService) {

        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.budgetRepository = budgetRepository;
        this.notificationService = notificationService;
    }

    // =========================================================
    // CREATE TRANSACTION
    // =========================================================

    @Transactional
    public TransactionResponse create(
            String email,
            CreateTransactionRequest request) {

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        Account account =
                accountRepository.findByIdAndUserId(
                                request.getAccountId(),
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Account not found"
                                ));

        Category category = null;

        if (request.getCategoryId() != null) {

            category =
                    categoryRepository.findByIdAndUserId(
                                    request.getCategoryId(),
                                    user.getId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Category not found"
                                    ));

            if (category.getType() != request.getType()) {

                throw new BadRequestException(
                        "Category type must match transaction type"
                );
            }
        }

        if (request.getType() == TransactionType.TRANSFER) {

            throw new BadRequestException(
                    "Use the transfer endpoint for transfers"
            );
        }

        Transaction transaction =
                new Transaction();

        transaction.setAmount(
                request.getAmount()
        );

        transaction.setType(
                request.getType()
        );

        transaction.setDescription(
                request.getDescription()
        );

        if (request.getTransactionDate() != null) {

            transaction.setTransactionDate(
                    request.getTransactionDate()
            );

        } else {

            transaction.setTransactionDate(
                    LocalDateTime.now()
            );
        }

        transaction.setUser(user);
        transaction.setAccount(account);
        transaction.setCategory(category);

        updateAccountBalance(
                account,
                request.getAmount(),
                request.getType()
        );

        Transaction saved =
                transactionRepository.save(transaction);

        if (request.getType() == TransactionType.EXPENSE
                && category != null) {

            checkBudgets(
                    user,
                    category,
                    saved.getTransactionDate()
            );
        }

        return mapToResponse(saved);
    }

    // =========================================================
    // GET FILTERED TRANSACTIONS
    // =========================================================

    public Page<TransactionResponse> getFilteredTransactions(
            String email,
            TransactionType type,
            Long accountId,
            Long categoryId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        Long userId = user.getId();

        // -----------------------------------------------------
        // VALIDATE ACCOUNT
        // -----------------------------------------------------

        if (accountId != null) {

            accountRepository
                    .findByIdAndUserId(
                            accountId,
                            userId
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Account not found"
                            ));
        }

        // -----------------------------------------------------
        // VALIDATE CATEGORY
        // -----------------------------------------------------

        if (categoryId != null) {

            categoryRepository
                    .findByIdAndUserId(
                            categoryId,
                            userId
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Category not found"
                            ));
        }

        // -----------------------------------------------------
        // VALIDATE DATE RANGE
        // -----------------------------------------------------

        if (startDate != null
                && endDate != null
                && !startDate.isBefore(endDate)) {

            throw new BadRequestException(
                    "End date must be after start date"
            );
        }

        return transactionRepository
                .findTransactionsWithFilters(
                        userId,
                        type,
                        accountId,
                        categoryId,
                        startDate,
                        endDate,
                        pageable
                )
                .map(this::mapToResponse);
    }

    // =========================================================
    // UPDATE ACCOUNT BALANCE
    // =========================================================

    private void updateAccountBalance(
            Account account,
            BigDecimal amount,
            TransactionType type) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Transaction amount must be greater than zero"
            );
        }

        if (type == TransactionType.INCOME) {

            account.setBalance(
                    account.getBalance()
                            .add(amount)
            );

        } else if (type == TransactionType.EXPENSE) {

            if (account.getBalance()
                    .compareTo(amount) < 0) {

                throw new InsufficientBalanceException(
                        "Insufficient balance"
                );
            }

            account.setBalance(
                    account.getBalance()
                            .subtract(amount)
            );

        } else {

            throw new BadRequestException(
                    "Invalid transaction type"
            );
        }
    }

    // =========================================================
    // CHECK BUDGETS
    // =========================================================

    private void checkBudgets(
            User user,
            Category category,
            LocalDateTime transactionDate) {

        List<Budget> budgets =
                budgetRepository.findByUserId(
                        user.getId()
                );

        for (Budget budget : budgets) {

            if (budget.getCategory() == null
                    || !budget.getCategory()
                    .getId()
                    .equals(category.getId())) {

                continue;
            }

            LocalDateTime start =
                    budget.getStartDate()
                            .atStartOfDay();

            LocalDateTime end =
                    budget.getEndDate()
                            .plusDays(1)
                            .atStartOfDay();

            if (transactionDate.isBefore(start)
                    || !transactionDate.isBefore(end)) {

                continue;
            }

            BigDecimal spent =
                    transactionRepository
                            .calculateCategorySpending(
                                    user.getId(),
                                    category.getId(),
                                    start,
                                    end
                            );

            if (spent == null) {
                spent = BigDecimal.ZERO;
            }

            BigDecimal budgetAmount =
                    budget.getAmount();

            if (budgetAmount == null
                    || budgetAmount.compareTo(
                    BigDecimal.ZERO
            ) <= 0) {

                continue;
            }

            BigDecimal percentage =
                    spent
                            .divide(
                                    budgetAmount,
                                    4,
                                    RoundingMode.HALF_UP
                            )
                            .multiply(
                                    BigDecimal.valueOf(100)
                            );

            if (percentage.compareTo(
                    BigDecimal.valueOf(100)
            ) >= 0) {

                notificationService
                        .createBudgetNotification(
                                user,
                                budget.getId(),
                                NotificationType.BUDGET_EXCEEDED,
                                "Budget exceeded for category: "
                                        + category.getName()
                                        + ". Spent ₹"
                                        + spent
                                        + " out of ₹"
                                        + budgetAmount
                        );

            } else if (percentage.compareTo(
                    BigDecimal.valueOf(80)
            ) >= 0) {

                notificationService
                        .createBudgetNotification(
                                user,
                                budget.getId(),
                                NotificationType.BUDGET_WARNING,
                                "Budget warning for category: "
                                        + category.getName()
                                        + ". You have used "
                                        + percentage.setScale(
                                        2,
                                        RoundingMode.HALF_UP
                                )
                                        + "% of your budget."
                        );
            }
        }
    }

    // =========================================================
    // TRANSFER
    // =========================================================

    @Transactional
    public TransferResponse transfer(
            String email,
            TransferRequest request) {

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        validateTransferRequest(request);

        String idempotencyKey = request.getIdempotencyKey();
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {

            idempotencyKey = idempotencyKey.trim();

            Transaction existing =
                    transactionRepository
                            .findByUserIdAndIdempotencyKey(
                                    user.getId(),
                                    idempotencyKey
                            )
                            .orElse(null);

            if (existing != null
                    && existing.getTransferReference() != null
                    && existing.getTransferDirection()
                    == TransferDirection.DEBIT) {

                boolean sameRequest =
                        existing.getAmount().compareTo(request.getAmount()) == 0
                                && (existing.getAccount().getId() == null
                                || existing.getAccount().getId().equals(
                                request.getSourceAccountId()))
                                && java.util.Objects.equals(
                                existing.getCounterpartyAccountId(),
                                request.getDestinationAccountId());

                if (!sameRequest) {
                    throw new BadRequestException(
                            "Idempotency key is already associated with a different transfer"
                    );
                }

                return new TransferResponse(
                        "Transfer already processed",
                        existing.getAmount(),
                        existing.getAccount().getId(),
                        existing.getCounterpartyAccountId(),
                        existing.getTransferReference()
                );
            }
        }

        Account source =
                accountRepository.findByIdAndUserId(
                                request.getSourceAccountId(),
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Source account not found"
                                ));

        Account destination =
                accountRepository.findByIdAndUserId(
                                request.getDestinationAccountId(),
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Destination account not found"
                                ));

        if (source.getBalance()
                .compareTo(request.getAmount()) < 0) {

            throw new InsufficientBalanceException(
                    "Insufficient balance"
            );
        }

        source.setBalance(
                source.getBalance()
                        .subtract(request.getAmount())
        );

        destination.setBalance(
                destination.getBalance()
                        .add(request.getAmount())
        );

        accountRepository.save(source);
        accountRepository.save(destination);

        String transferReference =
                java.util.UUID.randomUUID().toString();

        LocalDateTime transferDate = LocalDateTime.now();

        // Store both sides of the transfer so each account has a complete
        // transaction history. Both records share the same business reference.
        Transaction debit = new Transaction();
        debit.setAmount(request.getAmount());
        debit.setType(TransactionType.TRANSFER);
        debit.setDescription(request.getDescription());
        debit.setTransactionDate(transferDate);
        debit.setUser(user);
        debit.setAccount(source);
        debit.setTransferReference(transferReference);
        debit.setTransferDirection(TransferDirection.DEBIT);
        debit.setCounterpartyAccountId(destination.getId());

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            debit.setIdempotencyKey(idempotencyKey);
        }

        Transaction credit = new Transaction();
        credit.setAmount(request.getAmount());
        credit.setType(TransactionType.TRANSFER);
        credit.setDescription(request.getDescription());
        credit.setTransactionDate(transferDate);
        credit.setUser(user);
        credit.setAccount(destination);
        credit.setTransferReference(transferReference);
        credit.setTransferDirection(TransferDirection.CREDIT);
        credit.setCounterpartyAccountId(source.getId());

        transactionRepository.save(debit);
        transactionRepository.save(credit);

        return new TransferResponse(
                "Transfer successful",
                request.getAmount(),
                source.getId(),
                destination.getId(),
                transferReference
        );
    }

    private void validateTransferRequest(TransferRequest request) {

        if (request.getSourceAccountId()
                .equals(request.getDestinationAccountId())) {

            throw new BadRequestException(
                    "Source and destination accounts must be different"
            );
        }

        if (request.getAmount() == null
                || request.getAmount()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Transfer amount must be greater than zero"
            );
        }
    }

    // =========================================================
    // MAP ENTITY TO RESPONSE
    // =========================================================

    private TransactionResponse mapToResponse(
            Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getDescription(),
                transaction.getTransactionDate(),
                transaction.getAccount().getId(),
                transaction.getCategory() != null
                        ? transaction.getCategory().getId()
                        : null,
                transaction.getReference(),
                transaction.getTransferReference(),
                transaction.getTransferDirection(),
                transaction.getCounterpartyAccountId()
        );
    }
}