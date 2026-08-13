package com.irem.fairshare.settlement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

/** {@code fromUserId} proposes to pay {@code toUserId} the given amount to settle a debt. */
public record CreateSettlementRequest(
        @NotNull UUID fromUserId,
        @NotNull UUID toUserId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount
) {
}
