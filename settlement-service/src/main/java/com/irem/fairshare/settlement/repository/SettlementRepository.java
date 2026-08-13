package com.irem.fairshare.settlement.repository;

import com.irem.fairshare.settlement.model.Settlement;
import com.irem.fairshare.settlement.model.SettlementStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {

    List<Settlement> findByGroupIdOrderByRequestedAtDesc(UUID groupId);

    boolean existsByGroupIdAndFromUserIdAndToUserIdAndStatus(
            UUID groupId, UUID fromUserId, UUID toUserId, SettlementStatus status);

    List<Settlement> findByStatusAndExpiresAtBefore(SettlementStatus status, Instant cutoff);
}
