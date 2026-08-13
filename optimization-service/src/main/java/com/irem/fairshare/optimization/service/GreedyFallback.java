package com.irem.fairshare.optimization.service;

import com.irem.fairshare.optimization.model.Transfer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Greedy debt settlement: repeatedly match the largest debtor with the largest creditor.
 * Always produces a valid plan with at most (n-1) transfers, but not necessarily the
 * minimum. Used as a fast, dependency-free fallback when the CP-SAT solver is unavailable.
 */
@Component
public class GreedyFallback {

    private record Node(String person, long cents) {
    }

    public List<Transfer> settle(NetBalances balances) {
        PriorityQueue<Node> debtors = new PriorityQueue<>(
                Comparator.comparingLong(n -> n.cents)); // most negative first
        PriorityQueue<Node> creditors = new PriorityQueue<>(
                Comparator.comparingLong((Node n) -> n.cents).reversed()); // most positive first

        balances.debtors().forEach(p -> debtors.add(new Node(p.person(), p.cents())));
        balances.creditors().forEach(p -> creditors.add(new Node(p.person(), p.cents())));

        List<Transfer> transfers = new ArrayList<>();
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            Node debtor = debtors.poll();
            Node creditor = creditors.poll();

            long pay = Math.min(-debtor.cents(), creditor.cents());
            transfers.add(new Transfer(debtor.person(), creditor.person(),
                    NetBalances.fromCents(pay)));

            long debtorRemaining = debtor.cents() + pay;   // moves toward 0
            long creditorRemaining = creditor.cents() - pay;
            if (debtorRemaining < 0) {
                debtors.add(new Node(debtor.person(), debtorRemaining));
            }
            if (creditorRemaining > 0) {
                creditors.add(new Node(creditor.person(), creditorRemaining));
            }
        }
        return transfers;
    }
}
