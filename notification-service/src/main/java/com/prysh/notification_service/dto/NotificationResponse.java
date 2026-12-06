package com.prysh.notification_service.dto;

import com.prysh.notification_service.enums.NotificationStatus;
import com.prysh.notification_service.enums.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long userId,
        String title,
        String message,
        NotificationType type,
        NotificationStatus status,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {
}
