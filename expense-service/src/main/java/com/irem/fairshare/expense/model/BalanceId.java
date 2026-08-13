package com.irem.fairshare.expense.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Composite primary key for {@link Balance}. */
public class BalanceId implements Serializable {

    private UUID groupId;
    private UUID fromUserId;
    private UUID toUserId;

    public BalanceId() {
    }

    public BalanceId(UUID groupId, UUID fromUserId, UUID toUserId) {
        this.groupId = groupId;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
    }

    public UUID getGroupId() {
        return groupId;
    }

    public UUID getFromUserId() {
        return fromUserId;
    }

    public UUID getToUserId() {
        return toUserId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BalanceId that)) return false;
        return Objects.equals(groupId, that.groupId)
                && Objects.equals(fromUserId, that.fromUserId)
                && Objects.equals(toUserId, that.toUserId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, fromUserId, toUserId);
    }
}
