package com.irem.fairshare.notification.service;

import com.irem.fairshare.notification.model.ScheduledReminder;
import com.irem.fairshare.notification.repository.ScheduledReminderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Fires due reminders once per minute, turning each into a REMINDER notification. */
@Component
public class ReminderJob {

    private static final Logger log = LoggerFactory.getLogger(ReminderJob.class);

    private final ScheduledReminderRepository reminderRepository;
    private final NotificationService notificationService;

    public ReminderJob(ScheduledReminderRepository reminderRepository,
                       NotificationService notificationService) {
        this.reminderRepository = reminderRepository;
        this.notificationService = notificationService;
    }

    @Scheduled(fixedDelayString = "${fairshare.reminder.check-ms:60000}")
    @Transactional
    public void fireDueReminders() {
        List<ScheduledReminder> due = reminderRepository
                .findByFiredFalseAndCancelledFalseAndFireAtBefore(Instant.now());
        if (due.isEmpty()) {
            return;
        }
        for (ScheduledReminder reminder : due) {
            notificationService.create(reminder.getUserId(), NotificationService.REMINDER,
                    reminder.getTitle(), reminder.getBody());
            reminder.markFired();
            reminderRepository.save(reminder);
        }
        log.info("Fired {} reminder(s)", due.size());
    }
}
