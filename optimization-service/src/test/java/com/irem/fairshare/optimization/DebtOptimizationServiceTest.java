package com.irem.fairshare.optimization;

import com.irem.fairshare.optimization.model.Debt;
import com.irem.fairshare.optimization.model.OptimizationRequest;
import com.irem.fairshare.optimization.model.OptimizationResult;
import com.irem.fairshare.optimization.service.DebtOptimizationService;
import com.irem.fairshare.optimization.service.GreedyFallback;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DebtOptimizationServiceTest {

    private final DebtOptimizationService service =
            new DebtOptimizationService(new GreedyFallback(), 5.0);

    private static Debt debt(String from, String to, String amount) {
        return new Debt(from, to, new BigDecimal(amount));
    }

    @Test
    void reportsOriginalAndOptimizedCountsWithSavings() {
        List<Debt> debts = List.of(
                debt("ali", "ayse", "50.00"),
                debt("ali", "mehmet", "30.00"),
                debt("ayse", "mehmet", "20.00"),
                debt("mehmet", "zeynep", "40.00"),
                debt("zeynep", "ali", "25.00"));

        OptimizationResult result = service.optimize(new OptimizationRequest(debts));

        assertThat(result.originalTransferCount()).isEqualTo(5);
        assertThat(result.optimizedTransferCount()).isLessThanOrEqualTo(3);
        assertThat(result.savings()).isEqualTo("40%");
        assertThat(result.solver()).isIn("CP-SAT", "greedy");
        SettlementAssertions.assertSettles(debts, result.transfers());
    }

    @Test
    void emptyDebtsProduceNoTransfers() {
        OptimizationResult result = service.optimize(new OptimizationRequest(List.of()));

        assertThat(result.optimizedTransferCount()).isZero();
        assertThat(result.savings()).isEqualTo("0%");
    }
}
