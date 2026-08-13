package com.irem.fairshare.events;

import java.time.Instant;
import java.util.UUID;

/** Emitted when the payee rejects a settlement request. */
public record SettlementRejected(
        UUID settlementId,
        UUID groupId,
        UUID rejectedByUserId,
        String reason,
        Instant rejectedAt
) {
}
