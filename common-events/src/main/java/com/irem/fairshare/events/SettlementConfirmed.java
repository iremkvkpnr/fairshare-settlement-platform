package com.irem.fairshare.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Emitted when the payee confirms a settlement. expense-service consumes this
 * to reduce the outstanding debt. Group and amount are echoed so the consumer is stateless.
 */
public record SettlementConfirmed(
        UUID settlementId,
        UUID groupId,
        UUID fromUserId,
        UUID toUserId,
        BigDecimal amount,
        UUID confirmedByUserId,
        Instant confirmedAt
) {
}
