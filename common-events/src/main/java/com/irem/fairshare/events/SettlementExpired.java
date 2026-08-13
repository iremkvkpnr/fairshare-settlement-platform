package com.irem.fairshare.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Emitted when a PENDING settlement passes its 48h expiry window without a response.
 * Carries both parties so notification-service can inform them.
 */
public record SettlementExpired(
        UUID settlementId,
        UUID groupId,
        UUID fromUserId,
        UUID toUserId,
        Instant expiredAt
) {
}
