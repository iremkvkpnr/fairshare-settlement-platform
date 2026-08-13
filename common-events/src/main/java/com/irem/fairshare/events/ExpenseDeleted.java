package com.irem.fairshare.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Emitted when an expense is soft-deleted. Downstream services compensate
 * (reverse balances, notify members).
 */
public record ExpenseDeleted(
        UUID expenseId,
        UUID groupId,
        Instant deletedAt
) {
}
