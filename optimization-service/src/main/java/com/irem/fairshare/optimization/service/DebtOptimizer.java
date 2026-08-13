package com.irem.fairshare.optimization.service;

import com.google.ortools.Loader;
import com.google.ortools.sat.BoolVar;
import com.google.ortools.sat.CpModel;
import com.google.ortools.sat.CpSolver;
import com.google.ortools.sat.CpSolverStatus;
import com.google.ortools.sat.IntVar;
import com.google.ortools.sat.LinearExpr;
import com.irem.fairshare.optimization.model.Transfer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Minimum-transfer debt settlement modelled as a CP-SAT problem.
 *
 * <p>Decision variables {@code transfer[i][j]} (cents a debtor pays a creditor) with linked
 * indicators {@code isActive[i][j]}. Flow constraints force every debtor to pay exactly what
 * they owe and every creditor to receive exactly what they are owed; the objective minimises
 * the number of active transfers. This is the NP-hard "minimum cash flow" problem — greedy
 * matching is not optimal, but CP-SAT finds a provably minimal plan for realistic group sizes.
 */
public class DebtOptimizer {

    private static final Logger log = LoggerFactory.getLogger(DebtOptimizer.class);

    private static volatile boolean nativeLoaded = false;

    private final double maxSolveSeconds;

    public DebtOptimizer(double maxSolveSeconds) {
        this.maxSolveSeconds = maxSolveSeconds;
    }

    /** Loads OR-Tools native libraries once; returns false if unavailable on this platform. */
    public static synchronized boolean ensureNativeLoaded() {
        if (nativeLoaded) {
            return true;
        }
        try {
            Loader.loadNativeLibraries();
            nativeLoaded = true;
        } catch (Throwable t) {
            log.warn("OR-Tools native libraries unavailable, will fall back to greedy: {}",
                    t.getMessage());
        }
        return nativeLoaded;
    }

    public List<Transfer> minimize(NetBalances balances) {
        List<NetBalances.Position> debtors = balances.debtors();
        List<NetBalances.Position> creditors = balances.creditors();
        if (debtors.isEmpty() || creditors.isEmpty()) {
            return List.of();
        }

        long maxAmount = creditors.stream().mapToLong(NetBalances.Position::cents).sum();

        CpModel model = new CpModel();
        IntVar[][] transfer = new IntVar[debtors.size()][creditors.size()];
        BoolVar[][] isActive = new BoolVar[debtors.size()][creditors.size()];

        for (int i = 0; i < debtors.size(); i++) {
            for (int j = 0; j < creditors.size(); j++) {
                transfer[i][j] = model.newIntVar(0, maxAmount, "t_" + i + "_" + j);
                isActive[i][j] = model.newBoolVar("a_" + i + "_" + j);
                // isActive == 1  <=>  transfer >= 1  (amounts are integer cents)
                model.addGreaterOrEqual(transfer[i][j], 1).onlyEnforceIf(isActive[i][j]);
                model.addEquality(transfer[i][j], 0).onlyEnforceIf(isActive[i][j].not());
            }
        }

        // Each debtor pays exactly what they owe.
        for (int i = 0; i < debtors.size(); i++) {
            model.addEquality(LinearExpr.sum(transfer[i]), Math.abs(debtors.get(i).cents()));
        }

        // Each creditor receives exactly what they are owed.
        for (int j = 0; j < creditors.size(); j++) {
            IntVar[] column = new IntVar[debtors.size()];
            for (int i = 0; i < debtors.size(); i++) {
                column[i] = transfer[i][j];
            }
            model.addEquality(LinearExpr.sum(column), creditors.get(j).cents());
        }

        // Objective: fewest active transfers.
        BoolVar[] allActive = flatten(isActive);
        model.minimize(LinearExpr.sum(allActive));

        CpSolver solver = new CpSolver();
        solver.getParameters().setMaxTimeInSeconds(maxSolveSeconds);
        CpSolverStatus status = solver.solve(model);

        if (status != CpSolverStatus.OPTIMAL && status != CpSolverStatus.FEASIBLE) {
            throw new IllegalStateException("CP-SAT returned no solution: " + status);
        }

        List<Transfer> result = new ArrayList<>();
        for (int i = 0; i < debtors.size(); i++) {
            for (int j = 0; j < creditors.size(); j++) {
                long value = solver.value(transfer[i][j]);
                if (value > 0) {
                    result.add(new Transfer(debtors.get(i).person(), creditors.get(j).person(),
                            NetBalances.fromCents(value)));
                }
            }
        }
        return result;
    }

    private BoolVar[] flatten(BoolVar[][] grid) {
        List<BoolVar> flat = new ArrayList<>();
        for (BoolVar[] row : grid) {
            for (BoolVar v : row) {
                flat.add(v);
            }
        }
        return flat.toArray(new BoolVar[0]);
    }
}
