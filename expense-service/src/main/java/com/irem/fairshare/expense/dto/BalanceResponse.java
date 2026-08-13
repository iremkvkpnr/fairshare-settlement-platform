package com.irem.fairshare.expense.dto;

import java.math.BigDecimal;
import java.util.UUID;

/** A single net debt: {@code fromUserId} owes {@code toUserId} {@code amount}. */
public record BalanceResponse(
        UUID fromUserId,
        UUID toUserId,
        BigDecimal amount
) {
}
