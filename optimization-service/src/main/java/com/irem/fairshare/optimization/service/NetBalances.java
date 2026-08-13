package com.irem.fairshare.optimization.service;

import com.irem.fairshare.optimization.model.Debt;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reduces a set of directed debts to each person's net position, expressed in integer
 * cents so downstream solvers can use exact integer arithmetic.
 * Positive net = the person is owed money (creditor); negative = they owe (debtor).
 */
public final class NetBalances {

    /** A person and their non-zero net position in cents. */
    public record Position(String person, long cents) {
    }

    private final Map<String, Long> netCents;

    private NetBalances(Map<String, Long> netCents) {
        this.netCents = netCents;
    }

    public static NetBalances of(List<Debt> debts) {
        Map<String, Long> net = new LinkedHashMap<>();
        for (Debt d : debts) {
            long cents = toCents(d.amount());
            net.merge(d.from(), -cents, Long::sum);
            net.merge(d.to(), cents, Long::sum);
        }
        return new NetBalances(net);
    }

    public List<Position> debtors() {
        List<Position> list = new ArrayList<>();
        netCents.forEach((person, cents) -> {
            if (cents < 0) {
                list.add(new Position(person, cents));
            }
        });
        return list;
    }

    public List<Position> creditors() {
        List<Position> list = new ArrayList<>();
        netCents.forEach((person, cents) -> {
            if (cents > 0) {
                list.add(new Position(person, cents));
            }
        });
        return list;
    }

    public boolean isSettled() {
        return netCents.values().stream().allMatch(c -> c == 0);
    }

    public static long toCents(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    public static BigDecimal fromCents(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}
