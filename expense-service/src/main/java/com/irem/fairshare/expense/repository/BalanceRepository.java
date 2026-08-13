package com.irem.fairshare.expense.repository;

import com.irem.fairshare.expense.model.Balance;
import com.irem.fairshare.expense.model.BalanceId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BalanceRepository extends JpaRepository<Balance, BalanceId> {

    List<Balance> findByGroupId(UUID groupId);

    Optional<Balance> findByGroupIdAndFromUserIdAndToUserId(UUID groupId, UUID fromUserId, UUID toUserId);

    List<Balance> findByGroupIdAndFromUserIdOrGroupIdAndToUserId(
            UUID groupId1, UUID fromUserId, UUID groupId2, UUID toUserId);
}
