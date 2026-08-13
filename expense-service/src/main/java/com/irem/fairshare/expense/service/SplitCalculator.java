package com.irem.fairshare.expense.service;

import com.irem.fairshare.events.SplitType;
import com.irem.fairshare.expense.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Turns an expense total and a split strategy into a per-participant share map.
 * All arithmetic uses {@link BigDecimal} with 2-decimal, HALF_UP rounding.
 * Rounding remainders are absorbed by the first participant so shares always sum to the total.
 */
@Component
public class SplitCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int SCALE = 2;

    public Map<UUID, BigDecimal> calculate(BigDecimal total, List<UUID> participants,
                                           SplitType type, Map<UUID, BigDecimal> custom) {
        if (participants == null || participants.isEmpty()) {
            throw new ValidationException("participantIds must not be empty");
        }
        if (total == null || total.signum() <= 0) {
            throw new ValidationException("amount must be positive");
        }
        return switch (type) {
            case EQUAL -> equalSplit(total, participants);
            case PERCENTAGE -> percentageSplit(total, participants, requireCustom(custom));
            case EXACT -> exactSplit(total, participants, requireCustom(custom));
            case SHARES -> sharesSplit(total, participants, requireCustom(custom));
        };
    }

    private Map<UUID, BigDecimal> equalSplit(BigDecimal total, List<UUID> participants) {
        BigDecimal count = BigDecimal.valueOf(participants.size());
        BigDecimal share = total.divide(count, SCALE, RoundingMode.HALF_UP);
        BigDecimal remainder = total.subtract(share.multiply(count));
        Map<UUID, BigDecimal> result = new LinkedHashMap<>();
        for (int i = 0; i < participants.size(); i++) {
            result.put(participants.get(i), i == 0 ? share.add(remainder) : share);
        }
        return result;
    }

    private Map<UUID, BigDecimal> percentageSplit(BigDecimal total, List<UUID> participants,
                                                  Map<UUID, BigDecimal> custom) {
        BigDecimal sumPct = sumFor(participants, custom);
        if (sumPct.compareTo(HUNDRED) != 0) {
            throw new ValidationException("percentages must sum to 100, got " + sumPct);
        }
        Map<UUID, BigDecimal> result = new LinkedHashMap<>();
        BigDecimal allocated = BigDecimal.ZERO;
        for (int i = 0; i < participants.size(); i++) {
            UUID uid = participants.get(i);
            BigDecimal share = total.multiply(custom.get(uid))
                    .divide(HUNDRED, SCALE, RoundingMode.HALF_UP);
            result.put(uid, share);
            allocated = allocated.add(share);
        }
        return absorbRemainder(result, participants, total, allocated);
    }

    private Map<UUID, BigDecimal> exactSplit(BigDecimal total, List<UUID> participants,
                                             Map<UUID, BigDecimal> custom) {
        BigDecimal sum = sumFor(participants, custom);
        if (sum.compareTo(total) != 0) {
            throw new ValidationException("exact shares must sum to " + total + ", got " + sum);
        }
        Map<UUID, BigDecimal> result = new LinkedHashMap<>();
        for (UUID uid : participants) {
            result.put(uid, custom.get(uid).setScale(SCALE, RoundingMode.HALF_UP));
        }
        return result;
    }

    private Map<UUID, BigDecimal> sharesSplit(BigDecimal total, List<UUID> participants,
                                              Map<UUID, BigDecimal> custom) {
        BigDecimal totalShares = sumFor(participants, custom);
        if (totalShares.signum() <= 0) {
            throw new ValidationException("share weights must sum to a positive number");
        }
        Map<UUID, BigDecimal> result = new LinkedHashMap<>();
        BigDecimal allocated = BigDecimal.ZERO;
        for (UUID uid : participants) {
            BigDecimal share = total.multiply(custom.get(uid))
                    .divide(totalShares, SCALE, RoundingMode.HALF_UP);
            result.put(uid, share);
            allocated = allocated.add(share);
        }
        return absorbRemainder(result, participants, total, allocated);
    }

    /** Push any rounding drift onto the first participant so the shares sum exactly to total. */
    private Map<UUID, BigDecimal> absorbRemainder(Map<UUID, BigDecimal> result, List<UUID> participants,
                                                  BigDecimal total, BigDecimal allocated) {
        BigDecimal drift = total.subtract(allocated);
        if (drift.signum() != 0) {
            UUID first = participants.get(0);
            result.put(first, result.get(first).add(drift));
        }
        return result;
    }

    private BigDecimal sumFor(List<UUID> participants, Map<UUID, BigDecimal> custom) {
        BigDecimal sum = BigDecimal.ZERO;
        for (UUID uid : participants) {
            BigDecimal v = custom.get(uid);
            if (v == null) {
                throw new ValidationException("missing custom share for participant " + uid);
            }
            sum = sum.add(v);
        }
        return sum;
    }

    private Map<UUID, BigDecimal> requireCustom(Map<UUID, BigDecimal> custom) {
        if (custom == null || custom.isEmpty()) {
            throw new ValidationException("customShares is required for this split type");
        }
        return custom;
    }
}
