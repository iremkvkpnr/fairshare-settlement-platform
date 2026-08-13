package com.irem.fairshare.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Emitted when the payee rejects a settlement request.
 * {@code fromUserId} is the original requester, notified of the rejection.
 */
public record SettlementRejected(
        UUID settlementId,
        UUID groupId,
        UUID fromUserId,
        UUID rejectedByUserId,
        String reason,
        Instant rejectedAt
) {
}
