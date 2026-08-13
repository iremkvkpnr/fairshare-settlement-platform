package com.irem.fairshare.events;

import java.util.Map;
import java.util.UUID;

/**
 * A request to deliver a notification to a user. Currently produced by notification-service
 * itself (onto {@link Topics#NOTIFICATION_EVENTS}) as a hook for a future push-worker.
 */
public record NotificationRequested(
        UUID targetUserId,
        String type,
        String title,
        String body,
        Map<String, String> metadata
) {
}
