package com.irem.fairshare.settlement.dto;

import com.irem.fairshare.settlement.model.Settlement;
import com.irem.fairshare.settlement.model.SettlementStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SettlementResponse(
        UUID id,
        UUID groupId,
        UUID fromUserId,
        UUID toUserId,
        BigDecimal amount,
        SettlementStatus status,
        Instant requestedAt,
        Instant respondedAt,
        Instant completedAt,
        Instant expiresAt
) {
    public static SettlementResponse from(Settlement s) {
        return new SettlementResponse(s.getId(), s.getGroupId(), s.getFromUserId(), s.getToUserId(),
                s.getAmount(), s.getStatus(), s.getRequestedAt(), s.getRespondedAt(),
                s.getCompletedAt(), s.getExpiresAt());
    }
}
