package com.irem.fairshare.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Emitted when a user requests to settle a debt with another member. Starts the saga. */
public record SettlementRequested(
        UUID settlementId,
        UUID groupId,
        UUID fromUserId,
        UUID toUserId,
        BigDecimal amount,
        Instant requestedAt
) {
}
