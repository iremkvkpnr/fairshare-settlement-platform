package com.irem.fairshare.notification.repository;

import com.irem.fairshare.notification.model.ScheduledReminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScheduledReminderRepository extends JpaRepository<ScheduledReminder, UUID> {

    List<ScheduledReminder> findByFiredFalseAndCancelledFalseAndFireAtBefore(Instant cutoff);

    List<ScheduledReminder> findBySettlementIdAndFiredFalseAndCancelledFalse(UUID settlementId);
}
