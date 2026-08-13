package com.irem.fairshare.notification;

import com.irem.fairshare.notification.model.ScheduledReminder;
import com.irem.fairshare.notification.repository.ScheduledReminderRepository;
import com.irem.fairshare.notification.service.NotificationService;
import com.irem.fairshare.notification.service.ReminderJob;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReminderJobTest {

    @Test
    void firesDueRemindersAndMarksThemFired() {
        ScheduledReminderRepository repo = mock(ScheduledReminderRepository.class);
        NotificationService notifications = mock(NotificationService.class);
        when(notifications.create(any(), any(), any(), any())).thenReturn(Optional.empty());

        UUID user = UUID.randomUUID();
        ScheduledReminder due = new ScheduledReminder(UUID.randomUUID(), UUID.randomUUID(),
                user, "Hatırlatma", "gövde", Instant.now().minusSeconds(10));
        when(repo.findByFiredFalseAndCancelledFalseAndFireAtBefore(any()))
                .thenReturn(List.of(due));

        new ReminderJob(repo, notifications).fireDueReminders();

        verify(notifications).create(eq(user), eq(NotificationService.REMINDER),
                eq("Hatırlatma"), eq("gövde"));
        verify(repo).save(due);
        assertThat(due.isFired()).isTrue();
    }

    @Test
    void doesNothingWhenNoRemindersDue() {
        ScheduledReminderRepository repo = mock(ScheduledReminderRepository.class);
        NotificationService notifications = mock(NotificationService.class);
        when(repo.findByFiredFalseAndCancelledFalseAndFireAtBefore(any()))
                .thenReturn(List.of());

        new ReminderJob(repo, notifications).fireDueReminders();

        verify(notifications, org.mockito.Mockito.never()).create(any(), any(), any(), any());
    }
}
