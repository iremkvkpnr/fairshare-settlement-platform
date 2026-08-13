package com.irem.fairshare.optimization.model;

import java.util.List;

/**
 * @param originalTransferCount  number of debts supplied
 * @param optimizedTransferCount number of transfers in the minimal plan
 * @param savings                human-readable reduction, e.g. "40%"
 * @param transfers              the minimal set of payments that settles everyone
 * @param solveTimeMs            wall-clock solve time
 * @param solver                 "CP-SAT" or "greedy" (fallback)
 */
public record OptimizationResult(
        int originalTransferCount,
        int optimizedTransferCount,
        String savings,
        List<Transfer> transfers,
        long solveTimeMs,
        String solver
) {
    public static String savingsPercent(int original, int optimized) {
        if (original <= 0) {
            return "0%";
        }
        int saved = Math.max(0, original - optimized);
        return Math.round(100.0 * saved / original) + "%";
    }
}
