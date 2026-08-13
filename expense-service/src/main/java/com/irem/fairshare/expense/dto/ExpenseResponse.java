package com.irem.fairshare.expense.dto;

import com.irem.fairshare.events.SplitType;
import com.irem.fairshare.expense.model.Expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ExpenseResponse(
        UUID id,
        UUID groupId,
        UUID payerId,
        BigDecimal amount,
        String description,
        SplitType splitType,
        String category,
        Map<UUID, BigDecimal> shares,
        Instant createdAt
) {
    public static ExpenseResponse from(Expense e, Map<UUID, BigDecimal> shares) {
        return new ExpenseResponse(e.getId(), e.getGroupId(), e.getPayerId(), e.getAmount(),
                e.getDescription(), e.getSplitType(), e.getCategory(), shares, e.getCreatedAt());
    }
}
