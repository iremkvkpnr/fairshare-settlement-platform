package com.irem.fairshare.notification.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.irem.fairshare.events.ExpenseCreated;
import com.irem.fairshare.events.SettlementConfirmed;
import com.irem.fairshare.events.SettlementExpired;
import com.irem.fairshare.events.SettlementRejected;
import com.irem.fairshare.events.SettlementRequested;
import com.irem.fairshare.events.Topics;
import com.irem.fairshare.notification.service.NotificationService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Single consumer for both expense-events and settlement-events. Dispatches on the
 * {@code event-type} header and turns each event into notifications and reminder scheduling.
 */
@Component
public class EventListener {

    private static final Logger log = LoggerFactory.getLogger(EventListener.class);

    private final NotificationService notifications;
    private final ObjectMapper objectMapper;
    private final long reminderFirstHours;
    private final long reminderFinalHours;

    public EventListener(NotificationService notifications, ObjectMapper objectMapper,
                         @Value("${fairshare.reminder.first-hours:24}") long reminderFirstHours,
                         @Value("${fairshare.reminder.final-hours:44}") long reminderFinalHours) {
        this.notifications = notifications;
        this.objectMapper = objectMapper;
        this.reminderFirstHours = reminderFirstHours;
        this.reminderFinalHours = reminderFinalHours;
    }

    @KafkaListener(topics = {Topics.EXPENSE_EVENTS, Topics.SETTLEMENT_EVENTS},
            groupId = "notification-consumer")
    public void onEvent(ConsumerRecord<String, String> record) throws Exception {
        String eventType = headerValue(record, Topics.EVENT_TYPE_HEADER);
        switch (eventType) {
            case "ExpenseCreated" -> handleExpenseCreated(parse(record, ExpenseCreated.class));
            case "SettlementRequested" -> handleSettlementRequested(parse(record, SettlementRequested.class));
            case "SettlementConfirmed" -> handleSettlementConfirmed(parse(record, SettlementConfirmed.class));
            case "SettlementRejected" -> handleSettlementRejected(parse(record, SettlementRejected.class));
            case "SettlementExpired" -> handleSettlementExpired(parse(record, SettlementExpired.class));
            default -> log.debug("Ignoring event type {}", eventType);
        }
    }

    private void handleExpenseCreated(ExpenseCreated e) {
        String body = "%s₺ harcama eklendi: %s".formatted(e.amount(), e.description());
        e.participantIds().stream()
                .filter(uid -> !uid.equals(e.payerId()))
                .forEach(uid -> notifications.create(uid, NotificationService.EXPENSE_ADDED,
                        "Yeni harcama", body));
    }

    private void handleSettlementRequested(SettlementRequested s) {
        notifications.create(s.toUserId(), NotificationService.SETTLEMENT_REQUEST,
                "Ödeme talebi", "Sana %s₺ ödeme talebi gönderildi".formatted(s.amount()));

        // Reminder cascade while it stays PENDING.
        notifications.scheduleReminder(s.settlementId(), s.toUserId(), "Ödeme hatırlatması",
                "%s₺ ödeme talebi hâlâ yanıt bekliyor".formatted(s.amount()),
                s.requestedAt().plus(reminderFirstHours, ChronoUnit.HOURS));
        notifications.scheduleReminder(s.settlementId(), s.toUserId(), "Son hatırlatma",
                "%s₺ ödeme talebi yakında zaman aşımına uğrayacak".formatted(s.amount()),
                s.requestedAt().plus(reminderFinalHours, ChronoUnit.HOURS));
    }

    private void handleSettlementConfirmed(SettlementConfirmed s) {
        notifications.create(s.fromUserId(), NotificationService.SETTLEMENT_CONFIRMED,
                "Ödeme onaylandı", "%s₺ ödemen onaylandı".formatted(s.amount()));
        cancel(s.settlementId());
    }

    private void handleSettlementRejected(SettlementRejected s) {
        notifications.create(s.fromUserId(), NotificationService.SETTLEMENT_REJECTED,
                "Ödeme reddedildi", "Ödeme talebin reddedildi: " + s.reason());
        cancel(s.settlementId());
    }

    private void handleSettlementExpired(SettlementExpired s) {
        notifications.create(s.fromUserId(), NotificationService.SETTLEMENT_EXPIRED,
                "Ödeme zaman aşımı", "Ödeme talebin zaman aşımına uğradı");
        notifications.create(s.toUserId(), NotificationService.SETTLEMENT_EXPIRED,
                "Ödeme zaman aşımı", "Yanıtlanmayan ödeme talebi zaman aşımına uğradı");
        cancel(s.settlementId());
    }

    private void cancel(UUID settlementId) {
        int cancelled = notifications.cancelReminders(settlementId);
        if (cancelled > 0) {
            log.debug("Cancelled {} reminder(s) for settlement {}", cancelled, settlementId);
        }
    }

    private <T> T parse(ConsumerRecord<String, String> record, Class<T> type) throws Exception {
        return objectMapper.readValue(record.value(), type);
    }

    private String headerValue(ConsumerRecord<String, String> record, String key) {
        Header header = record.headers().lastHeader(key);
        return header == null ? "unknown" : new String(header.value(), StandardCharsets.UTF_8);
    }
}
