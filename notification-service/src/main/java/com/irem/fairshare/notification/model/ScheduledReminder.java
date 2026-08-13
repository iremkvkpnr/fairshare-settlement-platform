package com.irem.fairshare.notification.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** A future reminder tied to a settlement; fired by ReminderJob unless cancelled first. */
@Entity
@Table(name = "scheduled_reminders")
public class ScheduledReminder {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "settlement_id", nullable = false)
    private UUID settlementId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String body;

    @Column(name = "fire_at", nullable = false)
    private Instant fireAt;

    @Column(nullable = false)
    private boolean fired = false;

    @Column(nullable = false)
    private boolean cancelled = false;

    protected ScheduledReminder() {
    }

    public ScheduledReminder(UUID id, UUID settlementId, UUID userId,
                             String title, String body, Instant fireAt) {
        this.id = id;
        this.settlementId = settlementId;
        this.userId = userId;
        this.title = title;
        this.body = body;
        this.fireAt = fireAt;
    }

    public void markFired() {
        this.fired = true;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSettlementId() {
        return settlementId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public Instant getFireAt() {
        return fireAt;
    }

    public boolean isFired() {
        return fired;
    }

    public boolean isCancelled() {
        return cancelled;
    }
}
