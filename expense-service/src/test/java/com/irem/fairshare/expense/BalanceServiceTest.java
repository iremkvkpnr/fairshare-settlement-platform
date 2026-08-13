package com.irem.fairshare.expense;

import com.irem.fairshare.expense.dto.BalanceResponse;
import com.irem.fairshare.expense.model.Balance;
import com.irem.fairshare.expense.repository.BalanceRepository;
import com.irem.fairshare.expense.service.BalanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

/**
 * Uses an in-memory map behind a mocked repository to verify balance netting
 * without a database.
 */
class BalanceServiceTest {

    private static final UUID G = UUID.randomUUID();
    private static final UUID A = UUID.randomUUID();
    private static final UUID B = UUID.randomUUID();

    private Map<String, Balance> store;
    private BalanceService service;

    private static String key(UUID g, UUID from, UUID to) {
        return g + "|" + from + "|" + to;
    }

    @BeforeEach
    void setUp() {
        store = new LinkedHashMap<>();
        BalanceRepository repo = Mockito.mock(BalanceRepository.class);

        when(repo.findByGroupIdAndFromUserIdAndToUserId(any(), any(), any()))
                .thenAnswer(inv -> Optional.ofNullable(
                        store.get(key(inv.getArgument(0), inv.getArgument(1), inv.getArgument(2)))));

        when(repo.findByGroupId(any()))
                .thenAnswer(inv -> store.values().stream()
                        .filter(b -> b.getGroupId().equals(inv.getArgument(0)))
                        .toList());

        when(repo.save(any(Balance.class))).thenAnswer(inv -> {
            Balance b = inv.getArgument(0);
            store.put(key(b.getGroupId(), b.getFromUserId(), b.getToUserId()), b);
            return b;
        });

        doAnswer(inv -> {
            Balance b = inv.getArgument(0);
            store.remove(key(b.getGroupId(), b.getFromUserId(), b.getToUserId()));
            return null;
        }).when(repo).delete(any(Balance.class));

        service = new BalanceService(repo);
    }

    @Test
    void addDebtCreatesForwardBalance() {
        service.addDebt(G, A, B, new BigDecimal("50.00"));

        List<BalanceResponse> balances = service.getNetBalances(G);
        assertThat(balances).hasSize(1);
        assertThat(balances.get(0).fromUserId()).isEqualTo(A);
        assertThat(balances.get(0).toUserId()).isEqualTo(B);
        assertThat(balances.get(0).amount()).isEqualByComparingTo("50.00");
    }

    @Test
    void reverseDebtNetsAgainstExisting() {
        service.addDebt(G, A, B, new BigDecimal("50.00"));
        service.addDebt(G, B, A, new BigDecimal("30.00"));

        List<BalanceResponse> balances = service.getNetBalances(G);
        assertThat(balances).hasSize(1);
        assertThat(balances.get(0).fromUserId()).isEqualTo(A);
        assertThat(balances.get(0).amount()).isEqualByComparingTo("20.00");
    }

    @Test
    void equalReverseDebtCancelsCompletely() {
        service.addDebt(G, A, B, new BigDecimal("50.00"));
        service.addDebt(G, B, A, new BigDecimal("50.00"));

        assertThat(service.getNetBalances(G)).isEmpty();
    }

    @Test
    void largerReverseDebtFlipsDirection() {
        service.addDebt(G, A, B, new BigDecimal("50.00"));
        service.addDebt(G, B, A, new BigDecimal("80.00"));

        List<BalanceResponse> balances = service.getNetBalances(G);
        assertThat(balances).hasSize(1);
        assertThat(balances.get(0).fromUserId()).isEqualTo(B);
        assertThat(balances.get(0).toUserId()).isEqualTo(A);
        assertThat(balances.get(0).amount()).isEqualByComparingTo("30.00");
    }

    @Test
    void reduceDebtLowersOutstanding() {
        service.addDebt(G, A, B, new BigDecimal("50.00"));
        service.reduceDebt(G, A, B, new BigDecimal("20.00"));

        List<BalanceResponse> balances = service.getNetBalances(G);
        assertThat(balances).hasSize(1);
        assertThat(balances.get(0).amount()).isEqualByComparingTo("30.00");
    }
}
