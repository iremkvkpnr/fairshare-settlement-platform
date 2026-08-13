package com.irem.fairshare.expense.service;

import com.irem.fairshare.expense.dto.BalanceResponse;
import com.irem.fairshare.expense.dto.OptimizationDtos.OptimizationResult;
import com.irem.fairshare.expense.dto.OptimizationDtos.OptimizeDebt;
import com.irem.fairshare.expense.dto.OptimizationDtos.OptimizeRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

/** Calls optimization-service to turn a group's net balances into a minimal transfer plan. */
@Service
public class OptimizationClient {

    private final RestClient restClient;
    private final BalanceService balanceService;

    public OptimizationClient(RestClient optimizationRestClient, BalanceService balanceService) {
        this.restClient = optimizationRestClient;
        this.balanceService = balanceService;
    }

    public OptimizationResult optimizeGroup(UUID groupId) {
        List<OptimizeDebt> debts = balanceService.getNetBalances(groupId).stream()
                .map(this::toDebt)
                .toList();

        return restClient.post()
                .uri("/api/optimize")
                .body(new OptimizeRequest(debts))
                .retrieve()
                .body(OptimizationResult.class);
    }

    private OptimizeDebt toDebt(BalanceResponse b) {
        return new OptimizeDebt(b.fromUserId().toString(), b.toUserId().toString(), b.amount());
    }
}
