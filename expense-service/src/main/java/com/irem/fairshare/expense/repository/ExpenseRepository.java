package com.irem.fairshare.expense.repository;

import com.irem.fairshare.expense.model.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    Page<Expense> findByGroupIdAndDeletedFalseOrderByCreatedAtDesc(UUID groupId, Pageable pageable);
}
