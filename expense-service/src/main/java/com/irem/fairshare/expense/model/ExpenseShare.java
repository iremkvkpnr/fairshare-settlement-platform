package com.irem.fairshare.expense.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "expense_shares")
@IdClass(ExpenseShareId.class)
public class ExpenseShare {

    @Id
    @Column(name = "expense_id", nullable = false)
    private UUID expenseId;

    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "share_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal shareAmount;

    protected ExpenseShare() {
    }

    public ExpenseShare(UUID expenseId, UUID userId, BigDecimal shareAmount) {
        this.expenseId = expenseId;
        this.userId = userId;
        this.shareAmount = shareAmount;
    }

    public UUID getExpenseId() {
        return expenseId;
    }

    public UUID getUserId() {
        return userId;
    }

    public BigDecimal getShareAmount() {
        return shareAmount;
    }
}
