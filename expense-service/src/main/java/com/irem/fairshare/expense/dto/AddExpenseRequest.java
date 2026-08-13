package com.irem.fairshare.expense.dto;

import com.irem.fairshare.events.SplitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @param customShares required for PERCENTAGE (userId to percent), EXACT (userId to amount)
 *                     and SHARES (userId to weight); ignored for EQUAL.
 */
public record AddExpenseRequest(
        @NotNull UUID payerId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @Size(max = 200) String description,
        @NotNull SplitType splitType,
        @NotEmpty List<UUID> participantIds,
        Map<UUID, BigDecimal> customShares,
        String category
) {
}
