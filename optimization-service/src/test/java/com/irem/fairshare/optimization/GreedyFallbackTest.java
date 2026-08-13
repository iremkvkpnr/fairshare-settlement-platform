package com.irem.fairshare.optimization;

import com.irem.fairshare.optimization.model.Debt;
import com.irem.fairshare.optimization.model.Transfer;
import com.irem.fairshare.optimization.service.GreedyFallback;
import com.irem.fairshare.optimization.service.NetBalances;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GreedyFallbackTest {

    private final GreedyFallback greedy = new GreedyFallback();

    private static Debt debt(String from, String to, String amount) {
        return new Debt(from, to, new BigDecimal(amount));
    }

    @Test
    void settlesSimpleThreePersonCircle() {
        List<Debt> debts = List.of(
                debt("ali", "ayse", "30.00"),
                debt("ayse", "mehmet", "30.00"),
                debt("mehmet", "ali", "30.00"));
        // Everyone is net zero -> no transfers needed.
        List<Transfer> transfers = greedy.settle(NetBalances.of(debts));

        assertThat(transfers).isEmpty();
        SettlementAssertions.assertSettles(debts, transfers);
    }

    @Test
    void settlesFivePersonExample() {
        List<Debt> debts = List.of(
                debt("ali", "ayse", "50.00"),
                debt("ali", "mehmet", "30.00"),
                debt("ayse", "mehmet", "20.00"),
                debt("mehmet", "zeynep", "40.00"),
                debt("zeynep", "ali", "25.00"));

        List<Transfer> transfers = greedy.settle(NetBalances.of(debts));

        SettlementAssertions.assertSettles(debts, transfers);
        // At most (participants - 1) transfers.
        assertThat(transfers.size()).isLessThanOrEqualTo(3);
    }

    @Test
    void handlesUnevenAmounts() {
        List<Debt> debts = List.of(
                debt("a", "b", "12.33"),
                debt("c", "b", "7.67"),
                debt("a", "d", "5.00"));

        List<Transfer> transfers = greedy.settle(NetBalances.of(debts));

        SettlementAssertions.assertSettles(debts, transfers);
    }
}
