package com.fintrack.service;

import com.fintrack.dto.NotificationResponse;
import com.fintrack.entity.Notification;
import com.fintrack.entity.NotificationType;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.NotificationRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // CREATE GENERAL NOTIFICATION
    // =========================================================

    @Transactional
    public void createNotification(
            User user,
            String message) {

        createNotification(
                user,
                NotificationType.GENERAL,
                null,
                message
        );
    }

    // =========================================================
    // CREATE TYPED NOTIFICATION
    // =========================================================

    @Transactional
    public void createNotification(
            User user,
            NotificationType type,
            Long referenceId,
            String message) {

        if (user == null) {
            throw new BadRequestException(
                    "User is required"
            );
        }

        if (type == null) {
            throw new BadRequestException(
                    "Notification type is required"
            );
        }

        if (message == null
                || message.trim().isEmpty()) {

            throw new BadRequestException(
                    "Notification message is required"
            );
        }

        Notification notification =
                new Notification();

        notification.setMessage(
                message.trim()
        );

        notification.setUser(user);
        notification.setType(type);
        notification.setReferenceId(referenceId);

        notificationRepository.save(notification);
    }

    // =========================================================
    // GET USER NOTIFICATIONS
    // =========================================================

    public List<NotificationResponse> getNotifications(
            String email) {

        User user = getUser(email);

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(
                        user.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // MARK AS READ
    // =========================================================

    @Transactional
    public void markAsRead(
            String email,
            Long notificationId) {

        if (notificationId == null) {
            throw new BadRequestException(
                    "Notification ID is required"
            );
        }

        User user = getUser(email);

        Notification notification =
                notificationRepository
                        .findByIdAndUserId(
                                notificationId,
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found"
                                ));

        notification.setRead(true);
    }

    // =========================================================
    // CREATE BUDGET NOTIFICATION
    // =========================================================

    @Transactional
    public void createBudgetNotification(
            User user,
            Long budgetId,
            NotificationType type,
            String message) {

        if (user == null) {
            throw new BadRequestException(
                    "User is required"
            );
        }

        if (budgetId == null) {
            throw new BadRequestException(
                    "Budget ID is required"
            );
        }

        if (type == null) {
            throw new BadRequestException(
                    "Notification type is required"
            );
        }

        if (message == null
                || message.trim().isEmpty()) {

            throw new BadRequestException(
                    "Notification message is required"
            );
        }

        boolean alreadyExists =
                notificationRepository
                        .existsByUserIdAndTypeAndReferenceId(
                                user.getId(),
                                type,
                                budgetId
                        );

        if (alreadyExists) {
            return;
        }

        Notification notification =
                new Notification();

        notification.setMessage(
                message.trim()
        );

        notification.setUser(user);
        notification.setType(type);
        notification.setReferenceId(budgetId);

        notificationRepository.save(notification);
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

    private NotificationResponse mapToResponse(
            Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}