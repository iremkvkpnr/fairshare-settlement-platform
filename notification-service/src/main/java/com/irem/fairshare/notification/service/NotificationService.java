package com.irem.fairshare.notification.service;

import com.irem.fairshare.notification.dto.PreferenceRequest;
import com.irem.fairshare.notification.model.Notification;
import com.irem.fairshare.notification.model.NotificationPreference;
import com.irem.fairshare.notification.model.ScheduledReminder;
import com.irem.fairshare.notification.repository.NotificationPreferenceRepository;
import com.irem.fairshare.notification.repository.NotificationRepository;
import com.irem.fairshare.notification.repository.ScheduledReminderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    // Notification type constants.
    public static final String EXPENSE_ADDED = "EXPENSE_ADDED";
    public static final String SETTLEMENT_REQUEST = "SETTLEMENT_REQUEST";
    public static final String SETTLEMENT_CONFIRMED = "SETTLEMENT_CONFIRMED";
    public static final String SETTLEMENT_REJECTED = "SETTLEMENT_REJECTED";
    public static final String SETTLEMENT_EXPIRED = "SETTLEMENT_EXPIRED";
    public static final String REMINDER = "REMINDER";

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final ScheduledReminderRepository reminderRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               NotificationPreferenceRepository preferenceRepository,
                               ScheduledReminderRepository reminderRepository) {
        this.notificationRepository = notificationRepository;
        this.preferenceRepository = preferenceRepository;
        this.reminderRepository = reminderRepository;
    }

    /** Creates a notification unless the user has opted out of its category. */
    @Transactional
    public Optional<Notification> create(UUID userId, String type, String title, String body) {
        if (!allowed(userId, type)) {
            log.debug("Suppressed {} for {} by preference", type, userId);
            return Optional.empty();
        }
        Notification n = new Notification(UUID.randomUUID(), userId, type, title, body);
        return Optional.of(notificationRepository.save(n));
    }

    @Transactional(readOnly = true)
    public Page<Notification> list(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional
    public void markRead(UUID notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new com.irem.fairshare.notification.exception.NotFoundException(
                        "notification " + notificationId + " not found"));
        n.markRead();
        notificationRepository.save(n);
    }

    @Transactional
    public NotificationPreference getOrCreatePreferences(UUID userId) {
        return preferenceRepository.findById(userId)
                .orElseGet(() -> preferenceRepository.save(new NotificationPreference(userId)));
    }

    @Transactional
    public NotificationPreference updatePreferences(UUID userId, PreferenceRequest request) {
        NotificationPreference pref = getOrCreatePreferences(userId);
        if (request.expenseAdded() != null) {
            pref.setExpenseAdded(request.expenseAdded());
        }
        if (request.settlementRequests() != null) {
            pref.setSettlementRequests(request.settlementRequests());
        }
        if (request.reminders() != null) {
            pref.setReminders(request.reminders());
        }
        return preferenceRepository.save(pref);
    }

    /** Schedules a reminder for a settlement, respecting the user's reminder preference. */
    @Transactional
    public void scheduleReminder(UUID settlementId, UUID userId, String title, String body, Instant fireAt) {
        if (!allowed(userId, REMINDER)) {
            return;
        }
        reminderRepository.save(new ScheduledReminder(
                UUID.randomUUID(), settlementId, userId, title, body, fireAt));
    }

    /** Cancels all still-pending reminders for a settlement (it was confirmed/rejected/expired). */
    @Transactional
    public int cancelReminders(UUID settlementId) {
        List<ScheduledReminder> pending =
                reminderRepository.findBySettlementIdAndFiredFalseAndCancelledFalse(settlementId);
        pending.forEach(ScheduledReminder::cancel);
        reminderRepository.saveAll(pending);
        return pending.size();
    }

    private boolean allowed(UUID userId, String type) {
        NotificationPreference pref = getOrCreatePreferences(userId);
        return switch (type) {
            case EXPENSE_ADDED -> pref.isExpenseAdded();
            case SETTLEMENT_REQUEST -> pref.isSettlementRequests();
            case REMINDER -> pref.isReminders();
            default -> true; // confirmations/rejections/expiries are always delivered
        };
    }
}
