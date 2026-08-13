package com.irem.fairshare.expense.repository;

import com.irem.fairshare.expense.model.OutboxEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEntry, Long> {

    List<OutboxEntry> findTop50ByPublishedFalseOrderByCreatedAtAsc();
}
