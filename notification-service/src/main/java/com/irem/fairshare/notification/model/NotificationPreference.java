package com.irem.fairshare.notification.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/** Per-user opt-outs. Defaults to everything enabled. */
@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "expense_added", nullable = false)
    private boolean expenseAdded = true;

    @Column(name = "settlement_req", nullable = false)
    private boolean settlementRequests = true;

    @Column(nullable = false)
    private boolean reminders = true;

    protected NotificationPreference() {
    }

    public NotificationPreference(UUID userId) {
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }

    public boolean isExpenseAdded() {
        return expenseAdded;
    }

    public void setExpenseAdded(boolean expenseAdded) {
        this.expenseAdded = expenseAdded;
    }

    public boolean isSettlementRequests() {
        return settlementRequests;
    }

    public void setSettlementRequests(boolean settlementRequests) {
        this.settlementRequests = settlementRequests;
    }

    public boolean isReminders() {
        return reminders;
    }

    public void setReminders(boolean reminders) {
        this.reminders = reminders;
    }
}
