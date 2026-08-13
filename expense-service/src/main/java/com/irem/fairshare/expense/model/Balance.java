package com.irem.fairshare.expense.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Directed balance: {@code fromUserId} owes {@code toUserId} {@code amount} within a group.
 * A single canonical row per ordered pair; the reverse direction is netted against it.
 */
@Entity
@Table(name = "balances")
@IdClass(BalanceId.class)
public class Balance {

    @Id
    @Column(name = "group_id", nullable = false)
    private UUID groupId;

    @Id
    @Column(name = "from_user_id", nullable = false)
    private UUID fromUserId;

    @Id
    @Column(name = "to_user_id", nullable = false)
    private UUID toUserId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Balance() {
    }

    public Balance(UUID groupId, UUID fromUserId, UUID toUserId, BigDecimal amount) {
        this.groupId = groupId;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.updatedAt = Instant.now();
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

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
        this.updatedAt = Instant.now();
    }
}
