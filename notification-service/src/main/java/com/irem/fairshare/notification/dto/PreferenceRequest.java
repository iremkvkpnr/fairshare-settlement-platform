package com.irem.fairshare.notification.dto;

/** Nullable fields leave the current value unchanged. */
public record PreferenceRequest(
        Boolean expenseAdded,
        Boolean settlementRequests,
        Boolean reminders
) {
}
