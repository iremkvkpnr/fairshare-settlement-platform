package com.irem.fairshare.settlement.model;

import com.irem.fairshare.settlement.exception.InvalidStateException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "settlements")
public class Settlement {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "group_id", nullable = false)
    private UUID groupId;

    @Column(name = "from_user_id", nullable = false)
    private UUID fromUserId;

    @Column(name = "to_user_id", nullable = false)
    private UUID toUserId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SettlementStatus status = SettlementStatus.PENDING;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt = Instant.now();

    @Column(name = "responded_at")
    private Instant respondedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected Settlement() {
    }

    public Settlement(UUID id, UUID groupId, UUID fromUserId, UUID toUserId,
                      BigDecimal amount, Instant expiresAt) {
        this.id = id;
        this.groupId = groupId;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.status = SettlementStatus.PENDING;
        this.requestedAt = Instant.now();
        this.expiresAt = expiresAt;
    }

    /** Guards the state machine: only a PENDING settlement may transition. */
    private void requirePending(String action) {
        if (status != SettlementStatus.PENDING) {
            throw new InvalidStateException(
                    "cannot " + action + " settlement " + id + " in status " + status);
        }
    }

    public void confirm() {
        requirePending("confirm");
        this.status = SettlementStatus.CONFIRMED;
        this.respondedAt = Instant.now();
        this.completedAt = this.respondedAt;
    }

    public void reject() {
        requirePending("reject");
        this.status = SettlementStatus.REJECTED;
        this.respondedAt = Instant.now();
    }

    public void expire() {
        requirePending("expire");
        this.status = SettlementStatus.EXPIRED;
        this.completedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getGroupId() {
        return groupId;
    }

    public UUID getFromUserId() {
        return fromUserId;
    }

    public UUID getToUserId() {
        return toUserId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public SettlementStatus getStatus() {
        return status;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getRespondedAt() {
        return respondedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
