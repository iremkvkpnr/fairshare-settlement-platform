package com.irem.fairshare.expense.controller;

import com.irem.fairshare.expense.dto.BalanceResponse;
import com.irem.fairshare.expense.dto.OptimizationDtos.OptimizationResult;
import com.irem.fairshare.expense.service.BalanceService;
import com.irem.fairshare.expense.service.GroupService;
import com.irem.fairshare.expense.service.OptimizationClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups/{groupId}/balances")
public class BalanceController {

    private final BalanceService balanceService;
    private final GroupService groupService;
    private final OptimizationClient optimizationClient;

    public BalanceController(BalanceService balanceService, GroupService groupService,
                             OptimizationClient optimizationClient) {
        this.balanceService = balanceService;
        this.groupService = groupService;
        this.optimizationClient = optimizationClient;
    }

    @GetMapping
    public List<BalanceResponse> netBalances(@PathVariable UUID groupId) {
        groupService.requireGroup(groupId);
        return balanceService.getNetBalances(groupId);
    }

    @GetMapping("/{userId}")
    public List<BalanceResponse> userBalances(@PathVariable UUID groupId, @PathVariable UUID userId) {
        groupService.requireGroup(groupId);
        return balanceService.getUserBalances(groupId, userId);
    }

    /** Minimal transfer plan computed by optimization-service (OR-Tools). */
    @GetMapping("/optimized")
    public OptimizationResult optimizedBalances(@PathVariable UUID groupId) {
        groupService.requireGroup(groupId);
        return optimizationClient.optimizeGroup(groupId);
    }
}
