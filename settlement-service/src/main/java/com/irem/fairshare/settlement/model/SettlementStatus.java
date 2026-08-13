package com.irem.fairshare.settlement.model;

/**
 * Settlement lifecycle. PENDING is the only non-terminal state.
 * <pre>
 *   PENDING --confirm--> CONFIRMED
 *   PENDING --reject---> REJECTED
 *   PENDING --timeout--> EXPIRED
 * </pre>
 */
public enum SettlementStatus {
    PENDING,
    CONFIRMED,
    REJECTED,
    EXPIRED;

    public boolean isTerminal() {
        return this != PENDING;
    }
}
