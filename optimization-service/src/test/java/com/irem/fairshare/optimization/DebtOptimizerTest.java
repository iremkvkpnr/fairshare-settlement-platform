package com.irem.fairshare.optimization;

import com.irem.fairshare.optimization.model.Debt;
import com.irem.fairshare.optimization.model.Transfer;
import com.irem.fairshare.optimization.service.DebtOptimizer;
import com.irem.fairshare.optimization.service.NetBalances;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Exercises the real CP-SAT solver. If OR-Tools native libraries cannot load on the
 * host, the tests are skipped rather than failed (the service falls back to greedy at runtime).
 */
class DebtOptimizerTest {

    private final DebtOptimizer optimizer = new DebtOptimizer(5.0);

    @BeforeAll
    static void loadNatives() {
        assumeTrue(DebtOptimizer.ensureNativeLoaded(), "OR-Tools native libraries unavailable");
    }

    private static Debt debt(String from, String to, String amount) {
        return new Debt(from, to, new BigDecimal(amount));
    }

    @Test
    void reducesFivePersonExampleToThreeTransfers() {
        List<Debt> debts = List.of(
                debt("ali", "ayse", "50.00"),
                debt("ali", "mehmet", "30.00"),
                debt("ayse", "mehmet", "20.00"),
                debt("mehmet", "zeynep", "40.00"),
                debt("zeynep", "ali", "25.00"));

        List<Transfer> transfers = optimizer.minimize(NetBalances.of(debts));

        SettlementAssertions.assertSettles(debts, transfers);
        // Only one net debtor (ali) exists, so the minimum is exactly 3 transfers.
        assertThat(transfers).hasSize(3);
        assertThat(transfers).allSatisfy(t -> assertThat(t.from()).isEqualTo("ali"));
    }

    @Test
    void everyoneNetZeroNeedsNoTransfers() {
        List<Debt> debts = List.of(
                debt("a", "b", "10.00"),
                debt("b", "a", "10.00"));

        assertThat(optimizer.minimize(NetBalances.of(debts))).isEmpty();
    }

    @Test
    void minimalPlanIsNoLargerThanNumberOfCreditorsPlusDebtors() {
        List<Debt> debts = List.of(
                debt("a", "b", "10.00"),
                debt("b", "c", "10.00"),
                debt("c", "d", "10.00"),
                debt("d", "a", "5.00"));

        List<Transfer> transfers = optimizer.minimize(NetBalances.of(debts));

        SettlementAssertions.assertSettles(debts, transfers);
        assertThat(transfers.size()).isLessThanOrEqualTo(3);
    }
}
