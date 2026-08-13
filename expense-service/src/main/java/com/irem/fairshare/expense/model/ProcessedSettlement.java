package com.irem.fairshare.expense.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** Marks a settlement whose balance effect has already been applied (consumer idempotency). */
@Entity
@Table(name = "processed_settlements")
public class ProcessedSettlement {

    @Id
    @Column(name = "settlement_id", nullable = false, updatable = false)
    private UUID settlementId;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt = Instant.now();

    protected ProcessedSettlement() {
    }

    public ProcessedSettlement(UUID settlementId) {
        this.settlementId = settlementId;
        this.processedAt = Instant.now();
    }

    public UUID getSettlementId() {
        return settlementId;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}
