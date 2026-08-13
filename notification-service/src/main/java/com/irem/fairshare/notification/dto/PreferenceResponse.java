package com.irem.fairshare.notification.dto;

import com.irem.fairshare.notification.model.NotificationPreference;

import java.util.UUID;

public record PreferenceResponse(
        UUID userId,
        boolean expenseAdded,
        boolean settlementRequests,
        boolean reminders
) {
    public static PreferenceResponse from(NotificationPreference p) {
        return new PreferenceResponse(p.getUserId(), p.isExpenseAdded(),
                p.isSettlementRequests(), p.isReminders());
    }
}
