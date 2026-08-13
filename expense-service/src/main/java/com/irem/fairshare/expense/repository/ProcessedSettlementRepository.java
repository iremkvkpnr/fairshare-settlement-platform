package com.irem.fairshare.expense.repository;

import com.irem.fairshare.expense.model.ProcessedSettlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProcessedSettlementRepository extends JpaRepository<ProcessedSettlement, UUID> {
}
