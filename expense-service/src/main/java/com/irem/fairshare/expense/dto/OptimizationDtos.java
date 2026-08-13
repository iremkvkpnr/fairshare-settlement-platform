package com.irem.fairshare.expense.dto;

import java.math.BigDecimal;
import java.util.List;

/** Wire DTOs for talking to optimization-service. */
public final class OptimizationDtos {

    private OptimizationDtos() {
    }

    public record OptimizeDebt(String from, String to, BigDecimal amount) {
    }

    public record OptimizeRequest(List<OptimizeDebt> debts) {
    }

    public record OptimizedTransfer(String from, String to, BigDecimal amount) {
    }

    public record OptimizationResult(
            int originalTransferCount,
            int optimizedTransferCount,
            String savings,
            List<OptimizedTransfer> transfers,
            long solveTimeMs,
            String solver
    ) {
    }
}
