package com.irem.fairshare.optimization.service;

import com.irem.fairshare.optimization.model.OptimizationRequest;
import com.irem.fairshare.optimization.model.OptimizationResult;
import com.irem.fairshare.optimization.model.Transfer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Entry point for optimization. Prefers the CP-SAT solver for a provably minimal transfer
 * plan and transparently falls back to the greedy algorithm if OR-Tools is unavailable or
 * errors out, so the endpoint always returns a valid settlement plan.
 */
@Service
public class DebtOptimizationService {

    private static final Logger log = LoggerFactory.getLogger(DebtOptimizationService.class);

    private final DebtOptimizer optimizer;
    private final GreedyFallback greedy;
    private final boolean nativeAvailable;

    public DebtOptimizationService(GreedyFallback greedy,
                                   @Value("${fairshare.optimization.max-solve-seconds:5.0}") double maxSolveSeconds) {
        this.greedy = greedy;
        this.optimizer = new DebtOptimizer(maxSolveSeconds);
        this.nativeAvailable = DebtOptimizer.ensureNativeLoaded();
        log.info("Debt optimizer ready (CP-SAT available: {})", nativeAvailable);
    }

    public OptimizationResult optimize(OptimizationRequest request) {
        NetBalances balances = NetBalances.of(request.debts());
        int original = request.debts().size();

        long start = System.nanoTime();
        List<Transfer> transfers;
        String solverName;
        if (nativeAvailable) {
            try {
                transfers = optimizer.minimize(balances);
                solverName = "CP-SAT";
            } catch (Exception e) {
                log.warn("CP-SAT failed, falling back to greedy: {}", e.getMessage());
                transfers = greedy.settle(balances);
                solverName = "greedy";
            }
        } else {
            transfers = greedy.settle(balances);
            solverName = "greedy";
        }
        long solveMs = (System.nanoTime() - start) / 1_000_000;

        return new OptimizationResult(original, transfers.size(),
                OptimizationResult.savingsPercent(original, transfers.size()),
                transfers, solveMs, solverName);
    }
}
