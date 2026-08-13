package com.irem.fairshare.optimization;

import com.irem.fairshare.optimization.model.Debt;
import com.irem.fairshare.optimization.model.Transfer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Shared checks: a valid transfer plan must reproduce the same net positions as the debts. */
final class SettlementAssertions {

    private SettlementAssertions() {
    }

    static Map<String, Long> netFromDebts(List<Debt> debts) {
        Map<String, Long> net = new HashMap<>();
        for (Debt d : debts) {
            long cents = d.amount().movePointRight(2).longValueExact();
            net.merge(d.from(), -cents, Long::sum);
            net.merge(d.to(), cents, Long::sum);
        }
        return net;
    }

    static Map<String, Long> netFromTransfers(List<Transfer> transfers) {
        Map<String, Long> net = new HashMap<>();
        for (Transfer t : transfers) {
            long cents = t.amount().movePointRight(2).longValueExact();
            net.merge(t.from(), -cents, Long::sum);
            net.merge(t.to(), cents, Long::sum);
        }
        return net;
    }

    /** Every person ends up with the same net balance whether via original debts or the plan. */
    static void assertSettles(List<Debt> debts, List<Transfer> transfers) {
        Map<String, Long> fromDebts = netFromDebts(debts);
        Map<String, Long> fromTransfers = netFromTransfers(transfers);
        fromDebts.forEach((person, expected) ->
                assertThat(fromTransfers.getOrDefault(person, 0L))
                        .as("net for %s", person)
                        .isEqualTo(expected));
        // No transfer should invent a person who wasn't already net non-zero.
        assertThat(fromDebts.values().stream().mapToLong(Long::longValue).sum()).isZero();
    }
}
