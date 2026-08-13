package com.irem.fairshare.expense.repository;

import com.irem.fairshare.expense.model.ExpenseShare;
import com.irem.fairshare.expense.model.ExpenseShareId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExpenseShareRepository extends JpaRepository<ExpenseShare, ExpenseShareId> {

    List<ExpenseShare> findByExpenseId(UUID expenseId);
}
