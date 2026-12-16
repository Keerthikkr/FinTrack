package com.fintrack.service;

import com.fintrack.entity.Budget;
import com.fintrack.entity.NotificationType;
import com.fintrack.repository.BudgetRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Component
public class BudgetNotificationScheduler {

    private final BudgetRepository budgetRepository;
    private final com.fintrack.repository.TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    public BudgetNotificationScheduler(
            BudgetRepository budgetRepository,
            com.fintrack.repository.TransactionRepository transactionRepository,
            NotificationService notificationService) {

        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.notificationService = notificationService;
    }

    @Scheduled(cron = "${app.scheduling.budget-check-cron:0 5 0 * * *}")
    public void checkBudgets() {

        for (Budget budget : budgetRepository.findAll()) {

            LocalDate today = LocalDate.now();

            if (today.isBefore(budget.getStartDate())
                    || today.isAfter(budget.getEndDate())) {
                continue;
            }

            BigDecimal spent =
                    transactionRepository
                            .calculateCategorySpending(
                                    budget.getUser().getId(),
                                    budget.getCategory().getId(),
                                    budget.getStartDate()
                                            .atStartOfDay(),
                                    budget.getEndDate()
                                            .plusDays(1)
                                            .atStartOfDay()
                            );

            BigDecimal percentage =
                    spent
                            .divide(
                                    budget.getAmount(),
                                    4,
                                    RoundingMode.HALF_UP
                            )
                            .multiply(
                                    BigDecimal.valueOf(100)
                            );

            if (percentage.compareTo(
                    BigDecimal.valueOf(100)) >= 0) {

                notificationService.createBudgetNotification(
                        budget.getUser(),
                        budget.getId(),
                        NotificationType.BUDGET_EXCEEDED,
                        "Your "
                                + budget.getCategory().getName()
                                + " budget has been exceeded."
                );

            } else if (percentage.compareTo(
                    BigDecimal.valueOf(80)) >= 0) {

                notificationService.createBudgetNotification(
                        budget.getUser(),
                        budget.getId(),
                        NotificationType.BUDGET_WARNING,
                        "Your "
                                + budget.getCategory().getName()
                                + " budget has reached "
                                + percentage
                                + "%."
                );
            }
        }
    }
}