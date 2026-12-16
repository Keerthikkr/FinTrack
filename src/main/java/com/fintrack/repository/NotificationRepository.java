package com.fintrack.repository;

import com.fintrack.entity.Notification;
import com.fintrack.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(
            Long userId
    );

    List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(
            Long userId
    );

    Optional<Notification> findByIdAndUserId(
            Long notificationId,
            Long userId
    );

    boolean existsByUserIdAndTypeAndReferenceId(
            Long userId,
            NotificationType type,
            Long referenceId
    );
}