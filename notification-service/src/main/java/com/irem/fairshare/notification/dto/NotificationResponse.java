package com.irem.fairshare.notification.dto;

import com.irem.fairshare.notification.model.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID userId,
        String type,
        String title,
        String body,
        boolean read,
        Instant createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getUserId(), n.getType(),
                n.getTitle(), n.getBody(), n.isRead(), n.getCreatedAt());
    }
}
