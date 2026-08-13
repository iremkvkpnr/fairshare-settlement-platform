package com.irem.fairshare.events;

/**
 * Kafka topic names shared across all services.
 * Consumers rely on the {@code event-type} header to distinguish event kinds
 * within a single topic.
 */
public final class Topics {

    public static final String EXPENSE_EVENTS = "expense-events";
    public static final String SETTLEMENT_EVENTS = "settlement-events";
    public static final String NOTIFICATION_EVENTS = "notification-events";

    /** Kafka header key carrying the concrete event type (e.g. "ExpenseCreated"). */
    public static final String EVENT_TYPE_HEADER = "event-type";

    private Topics() {
    }
}
