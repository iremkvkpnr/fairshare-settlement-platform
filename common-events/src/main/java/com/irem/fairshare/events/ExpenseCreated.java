package com.irem.fairshare.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Emitted by expense-service when a new expense is recorded.
 * Carries the resolved per-participant shares so downstream services need not recompute them.
 */
public record ExpenseCreated(
        UUID expenseId,
        UUID groupId,
        UUID payerId,
        BigDecimal amount,
        String description,
        List<UUID> participantIds,
        SplitType splitType,
        Map<UUID, BigDecimal> shares,
        Instant createdAt
) {
}
