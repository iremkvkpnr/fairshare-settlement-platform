package com.irem.fairshare.expense;

import com.irem.fairshare.events.SplitType;
import com.irem.fairshare.expense.exception.ValidationException;
import com.irem.fairshare.expense.service.SplitCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SplitCalculatorTest {

    private final SplitCalculator calc = new SplitCalculator();

    private static final UUID A = UUID.randomUUID();
    private static final UUID B = UUID.randomUUID();
    private static final UUID C = UUID.randomUUID();

    private BigDecimal sum(Map<UUID, BigDecimal> shares) {
        return shares.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Test
    void equalSplitDividesEvenly() {
        Map<UUID, BigDecimal> shares = calc.calculate(
                new BigDecimal("90.00"), List.of(A, B, C), SplitType.EQUAL, null);

        assertThat(shares).hasSize(3);
        assertThat(shares.get(A)).isEqualByComparingTo("30.00");
        assertThat(shares.get(B)).isEqualByComparingTo("30.00");
        assertThat(shares.get(C)).isEqualByComparingTo("30.00");
    }

    @Test
    void equalSplitAbsorbsRoundingRemainderOnFirstParticipant() {
        // 100 / 3 = 33.33 each -> 99.99, remainder 0.01 goes to first
        Map<UUID, BigDecimal> shares = calc.calculate(
                new BigDecimal("100.00"), List.of(A, B, C), SplitType.EQUAL, null);

        assertThat(shares.get(A)).isEqualByComparingTo("33.34");
        assertThat(shares.get(B)).isEqualByComparingTo("33.33");
        assertThat(shares.get(C)).isEqualByComparingTo("33.33");
        assertThat(sum(shares)).isEqualByComparingTo("100.00");
    }

    @Test
    void percentageSplitUsesCustomWeights() {
        Map<UUID, BigDecimal> shares = calc.calculate(
                new BigDecimal("200.00"), List.of(A, B), SplitType.PERCENTAGE,
                Map.of(A, new BigDecimal("25"), B, new BigDecimal("75")));

        assertThat(shares.get(A)).isEqualByComparingTo("50.00");
        assertThat(shares.get(B)).isEqualByComparingTo("150.00");
        assertThat(sum(shares)).isEqualByComparingTo("200.00");
    }

    @Test
    void percentageSplitRejectsNon100Total() {
        assertThatThrownBy(() -> calc.calculate(
                new BigDecimal("100.00"), List.of(A, B), SplitType.PERCENTAGE,
                Map.of(A, new BigDecimal("40"), B, new BigDecimal("50"))))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("sum to 100");
    }

    @Test
    void exactSplitMustSumToTotal() {
        Map<UUID, BigDecimal> shares = calc.calculate(
                new BigDecimal("70.00"), List.of(A, B), SplitType.EXACT,
                Map.of(A, new BigDecimal("20.00"), B, new BigDecimal("50.00")));

        assertThat(shares.get(A)).isEqualByComparingTo("20.00");
        assertThat(shares.get(B)).isEqualByComparingTo("50.00");
    }

    @Test
    void exactSplitRejectsMismatch() {
        assertThatThrownBy(() -> calc.calculate(
                new BigDecimal("70.00"), List.of(A, B), SplitType.EXACT,
                Map.of(A, new BigDecimal("20.00"), B, new BigDecimal("40.00"))))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void sharesSplitWeightsProportionally() {
        // A has weight 2, B weight 1 -> A pays twice B
        Map<UUID, BigDecimal> shares = calc.calculate(
                new BigDecimal("90.00"), List.of(A, B), SplitType.SHARES,
                Map.of(A, new BigDecimal("2"), B, new BigDecimal("1")));

        assertThat(shares.get(A)).isEqualByComparingTo("60.00");
        assertThat(shares.get(B)).isEqualByComparingTo("30.00");
        assertThat(sum(shares)).isEqualByComparingTo("90.00");
    }

    @Test
    void rejectsEmptyParticipants() {
        assertThatThrownBy(() -> calc.calculate(
                new BigDecimal("10.00"), List.of(), SplitType.EQUAL, null))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> calc.calculate(
                BigDecimal.ZERO, List.of(A), SplitType.EQUAL, null))
                .isInstanceOf(ValidationException.class);
    }
}
