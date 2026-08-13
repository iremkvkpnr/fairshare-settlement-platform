package com.irem.fairshare.expense.service;

import com.irem.fairshare.expense.config.RedisConfig;
import com.irem.fairshare.expense.dto.BalanceResponse;
import com.irem.fairshare.expense.model.Balance;
import com.irem.fairshare.expense.repository.BalanceRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Maintains directed, netted pairwise balances within a group.
 * Invariant: for any ordered pair (A,B) at most one of A→B and B→A is non-zero.
 */
@Service
public class BalanceService {

    private final BalanceRepository balanceRepository;

    public BalanceService(BalanceRepository balanceRepository) {
        this.balanceRepository = balanceRepository;
    }

    /** Records that {@code from} now owes {@code to} an additional {@code amount}, netting the reverse. */
    @Transactional
    @CacheEvict(value = RedisConfig.CACHE_BALANCES, key = "#groupId")
    public void addDebt(UUID groupId, UUID from, UUID to, BigDecimal amount) {
        if (from.equals(to) || amount.signum() == 0) {
            return;
        }
        Optional<Balance> reverse = balanceRepository
                .findByGroupIdAndFromUserIdAndToUserId(groupId, to, from);
        if (reverse.isPresent()) {
            BigDecimal reverseAmount = reverse.get().getAmount();
            int cmp = reverseAmount.compareTo(amount);
            if (cmp > 0) {
                // 'to' still owes 'from', just less
                setOrDelete(reverse.get(), reverseAmount.subtract(amount));
                return;
            }
            if (cmp == 0) {
                balanceRepository.delete(reverse.get());
                return;
            }
            // reverse fully cancelled; remainder flips to from→to
            balanceRepository.delete(reverse.get());
            upsertForward(groupId, from, to, amount.subtract(reverseAmount));
            return;
        }
        upsertForward(groupId, from, to, amount);
    }

    /**
     * Reduces the debt {@code from} owes {@code to} by {@code amount} (a confirmed settlement).
     * Equivalent to adding a debt in the opposite direction.
     */
    @Transactional
    @CacheEvict(value = RedisConfig.CACHE_BALANCES, key = "#groupId")
    public void reduceDebt(UUID groupId, UUID from, UUID to, BigDecimal amount) {
        addDebt(groupId, to, from, amount);
    }

    @Cacheable(value = RedisConfig.CACHE_BALANCES, key = "#groupId")
    @Transactional(readOnly = true)
    public List<BalanceResponse> getNetBalances(UUID groupId) {
        // Concrete ArrayList so the Redis JSON serializer can round-trip it (immutable
        // List implementations are not instantiable on cache read).
        return new ArrayList<>(getNetBalancesUncached(groupId));
    }

    @Transactional(readOnly = true)
    public List<BalanceResponse> getUserBalances(UUID groupId, UUID userId) {
        return getNetBalancesUncached(groupId).stream()
                .filter(b -> b.fromUserId().equals(userId) || b.toUserId().equals(userId))
                .toList();
    }

    private List<BalanceResponse> getNetBalancesUncached(UUID groupId) {
        return balanceRepository.findByGroupId(groupId).stream()
                .filter(b -> b.getAmount().signum() > 0)
                .map(b -> new BalanceResponse(b.getFromUserId(), b.getToUserId(), b.getAmount()))
                .toList();
    }

    private void upsertForward(UUID groupId, UUID from, UUID to, BigDecimal delta) {
        Balance forward = balanceRepository
                .findByGroupIdAndFromUserIdAndToUserId(groupId, from, to)
                .orElseGet(() -> new Balance(groupId, from, to, BigDecimal.ZERO));
        setOrDelete(forward, forward.getAmount().add(delta));
    }

    private void setOrDelete(Balance balance, BigDecimal newAmount) {
        if (newAmount.signum() <= 0) {
            if (balance.getGroupId() != null) {
                balanceRepository.delete(balance);
            }
        } else {
            balance.setAmount(newAmount);
            balanceRepository.save(balance);
        }
    }
}
