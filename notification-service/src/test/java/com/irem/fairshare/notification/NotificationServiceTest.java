package com.irem.fairshare.notification;

import com.irem.fairshare.notification.model.Notification;
import com.irem.fairshare.notification.model.NotificationPreference;
import com.irem.fairshare.notification.model.ScheduledReminder;
import com.irem.fairshare.notification.repository.NotificationPreferenceRepository;
import com.irem.fairshare.notification.repository.NotificationRepository;
import com.irem.fairshare.notification.repository.ScheduledReminderRepository;
import com.irem.fairshare.notification.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private static final UUID USER = UUID.randomUUID();
    private static final UUID SETTLEMENT = UUID.randomUUID();

    private NotificationRepository notificationRepository;
    private NotificationPreferenceRepository preferenceRepository;
    private ScheduledReminderRepository reminderRepository;
    private NotificationService service;
    private NotificationPreference prefs;

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        preferenceRepository = mock(NotificationPreferenceRepository.class);
        reminderRepository = mock(ScheduledReminderRepository.class);
        service = new NotificationService(notificationRepository, preferenceRepository, reminderRepository);

        prefs = new NotificationPreference(USER);
        when(preferenceRepository.findById(USER)).thenReturn(Optional.of(prefs));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));
        when(reminderRepository.save(any(ScheduledReminder.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void createsNotificationWhenAllowed() {
        Optional<Notification> created = service.create(USER,
                NotificationService.EXPENSE_ADDED, "Yeni harcama", "100₺");

        assertThat(created).isPresent();
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void suppressesExpenseNotificationWhenOptedOut() {
        prefs.setExpenseAdded(false);

        Optional<Notification> created = service.create(USER,
                NotificationService.EXPENSE_ADDED, "Yeni harcama", "100₺");

        assertThat(created).isEmpty();
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void alwaysDeliversConfirmationEvenIfExpenseOptedOut() {
        prefs.setExpenseAdded(false);

        Optional<Notification> created = service.create(USER,
                NotificationService.SETTLEMENT_CONFIRMED, "Onaylandı", "ok");

        assertThat(created).isPresent();
    }

    @Test
    void schedulesReminderWhenRemindersEnabled() {
        service.scheduleReminder(SETTLEMENT, USER, "Hatırlatma", "body",
                Instant.now().plusSeconds(3600));

        verify(reminderRepository).save(any(ScheduledReminder.class));
    }

    @Test
    void doesNotScheduleReminderWhenDisabled() {
        prefs.setReminders(false);

        service.scheduleReminder(SETTLEMENT, USER, "Hatırlatma", "body",
                Instant.now().plusSeconds(3600));

        verify(reminderRepository, never()).save(any(ScheduledReminder.class));
    }

    @Test
    void cancelRemindersCancelsAllPending() {
        ScheduledReminder r1 = new ScheduledReminder(UUID.randomUUID(), SETTLEMENT, USER,
                "t", "b", Instant.now().plusSeconds(3600));
        ScheduledReminder r2 = new ScheduledReminder(UUID.randomUUID(), SETTLEMENT, USER,
                "t", "b", Instant.now().plusSeconds(7200));
        when(reminderRepository.findBySettlementIdAndFiredFalseAndCancelledFalse(SETTLEMENT))
                .thenReturn(List.of(r1, r2));

        int cancelled = service.cancelReminders(SETTLEMENT);

        assertThat(cancelled).isEqualTo(2);
        assertThat(r1.isCancelled()).isTrue();
        assertThat(r2.isCancelled()).isTrue();
    }
}
