package com.irem.fairshare.expense.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Composite primary key for {@link ExpenseShare}. */
public class ExpenseShareId implements Serializable {

    private UUID expenseId;
    private UUID userId;

    public ExpenseShareId() {
    }

    public ExpenseShareId(UUID expenseId, UUID userId) {
        this.expenseId = expenseId;
        this.userId = userId;
    }

    public UUID getExpenseId() {
        return expenseId;
    }

    public UUID getUserId() {
        return userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExpenseShareId that)) return false;
        return Objects.equals(expenseId, that.expenseId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(expenseId, userId);
    }
}
