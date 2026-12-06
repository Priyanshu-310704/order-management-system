package com.prysh.notification_service.dto;

import com.prysh.notification_service.enums.NotificationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(
        @NotNull(message = "user id is required")
        Long userId,
        @NotNull(message = "title is required")
        @Size(max = 150)
        String title,
        @NotNull(message = "message is required")
        @Size(max = 1000)
        String message,
        @NotNull(message = "notification type is required")
        NotificationType type
) {
}
