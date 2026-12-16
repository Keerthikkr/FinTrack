package com.fintrack.service;

import com.fintrack.entity.Account;
import com.fintrack.entity.RecurringTransaction;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.TransactionType;
import com.fintrack.repository.RecurringTransactionRepository;
import com.fintrack.repository.TransactionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class RecurringTransactionScheduler {

    private final RecurringTransactionRepository recurringTransactionRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    public RecurringTransactionScheduler(
            RecurringTransactionRepository recurringTransactionRepository,
            TransactionRepository transactionRepository,
            NotificationService notificationService) {

        this.recurringTransactionRepository =
                recurringTransactionRepository;

        this.transactionRepository =
                transactionRepository;

        this.notificationService =
                notificationService;
    }

    // =========================================================
    // PROCESS RECURRING TRANSACTIONS
    // =========================================================

    /*
     * Runs every day at midnight.
     *
     * Finds active recurring transactions whose
     * execution date is today or earlier.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void processRecurringTransactions() {

        LocalDate today = LocalDate.now();

        List<RecurringTransaction> recurringTransactions =
                recurringTransactionRepository
                        .findByActiveTrueAndNextExecutionDateLessThanEqual(
                                today
                        );

        for (RecurringTransaction recurringTransaction :
                recurringTransactions) {

            processRecurringTransaction(
                    recurringTransaction,
                    today
            );
        }
    }

    // =========================================================
    // PROCESS ONE RECURRING TRANSACTION
    // =========================================================

    private void processRecurringTransaction(
            RecurringTransaction recurringTransaction,
            LocalDate today) {

        while (!recurringTransaction
                .getNextExecutionDate()
                .isAfter(today)) {

            boolean executed =
                    createTransaction(
                            recurringTransaction
                    );

            /*
             * Move to the next execution date regardless of
             * whether the current execution succeeded.
             *
             * This prevents an insufficient-balance recurring
             * transaction from being attempted indefinitely.
             */
            LocalDate executedDate =
                    recurringTransaction
                            .getNextExecutionDate();

            recurringTransaction.setNextExecutionDate(
                    calculateNextExecutionDate(
                            executedDate,
                            recurringTransaction
                    )
            );
        }

        recurringTransactionRepository.save(
                recurringTransaction
        );
    }

    // =========================================================
    // CREATE ACTUAL TRANSACTION
    // =========================================================

    private boolean createTransaction(
            RecurringTransaction recurringTransaction) {

        Account account =
                recurringTransaction.getAccount();

        BigDecimal amount =
                recurringTransaction.getAmount();

        TransactionType type =
                recurringTransaction.getType();

        // -----------------------------------------------------
        // INCOME
        // -----------------------------------------------------

        if (type == TransactionType.INCOME) {

            account.setBalance(
                    account.getBalance()
                            .add(amount)
            );
        }

        // -----------------------------------------------------
        // EXPENSE
        // -----------------------------------------------------

        else if (type == TransactionType.EXPENSE) {

            /*
             * Do not allow the recurring transaction to
             * make the account balance negative.
             */
            if (account.getBalance()
                    .compareTo(amount) < 0) {

                notificationService.createNotification(
                        recurringTransaction.getUser(),
                        com.fintrack.entity.NotificationType.RECURRING_TRANSACTION,
                        recurringTransaction.getId(),
                        "Recurring transaction skipped due to insufficient balance: "
                                + recurringTransaction.getDescription()
                                + " - ₹"
                                + amount
                );

                return false;
            }

            account.setBalance(
                    account.getBalance()
                            .subtract(amount)
            );
        }

        // -----------------------------------------------------
        // TRANSFER
        // -----------------------------------------------------

        else if (type == TransactionType.TRANSFER) {

            return false;
        }

        // -----------------------------------------------------
        // CREATE TRANSACTION RECORD
        // -----------------------------------------------------

        Transaction transaction =
                new Transaction();

        transaction.setAmount(amount);

        transaction.setType(type);

        transaction.setDescription(
                recurringTransaction.getDescription()
        );

        /*
         * The transaction happened on the scheduled date.
         */
        transaction.setTransactionDate(
                recurringTransaction
                        .getNextExecutionDate()
                        .atStartOfDay()
        );

        transaction.setUser(
                recurringTransaction.getUser()
        );

        transaction.setAccount(account);

        transaction.setCategory(
                recurringTransaction.getCategory()
        );

        transactionRepository.save(transaction);

        // -----------------------------------------------------
        // SUCCESS NOTIFICATION
        // -----------------------------------------------------

        String typeText =
                type == TransactionType.INCOME
                        ? "income"
                        : "expense";

        notificationService.createNotification(
                recurringTransaction.getUser(),
                com.fintrack.entity.NotificationType.RECURRING_TRANSACTION,
                recurringTransaction.getId(),
                "Recurring "
                        + typeText
                        + " executed: "
                        + (recurringTransaction.getDescription() != null
                        ? recurringTransaction.getDescription()
                        : "Recurring transaction")
                        + " - ₹"
                        + amount
        );

        return true;
    }

    // =========================================================
    // CALCULATE NEXT EXECUTION DATE
    // =========================================================

    private LocalDate calculateNextExecutionDate(
            LocalDate currentDate,
            RecurringTransaction recurringTransaction) {

        return switch (
                recurringTransaction.getFrequency()) {

            case DAILY ->
                    currentDate.plusDays(1);

            case WEEKLY ->
                    currentDate.plusWeeks(1);

            case MONTHLY -> {

                int originalDay =
                        currentDate.getDayOfMonth();

                LocalDate nextMonth =
                        currentDate.plusMonths(1);

                int lastDayOfNextMonth =
                        nextMonth.lengthOfMonth();

                int nextDay =
                        Math.min(
                                originalDay,
                                lastDayOfNextMonth
                        );

                yield nextMonth.withDayOfMonth(
                        nextDay
                );
            }

            case YEARLY -> {

                int originalMonth =
                        currentDate.getMonthValue();

                int originalDay =
                        currentDate.getDayOfMonth();

                LocalDate nextYear =
                        currentDate.plusYears(1);

                LocalDate targetMonth =
                        nextYear.withMonth(
                                originalMonth
                        );

                int lastDayOfTargetMonth =
                        targetMonth.lengthOfMonth();

                int nextDay =
                        Math.min(
                                originalDay,
                                lastDayOfTargetMonth
                        );

                yield targetMonth.withDayOfMonth(
                        nextDay
                );
            }
        };
    }
}