package com.irem.fairshare.events;

import java.time.Instant;
import java.util.UUID;

/** Emitted when a PENDING settlement passes its 48h expiry window without a response. */
public record SettlementExpired(
        UUID settlementId,
        UUID groupId,
        Instant expiredAt
) {
}
