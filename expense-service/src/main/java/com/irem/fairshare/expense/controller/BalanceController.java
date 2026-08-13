package com.irem.fairshare.expense.controller;

import com.irem.fairshare.expense.dto.BalanceResponse;
import com.irem.fairshare.expense.service.BalanceService;
import com.irem.fairshare.expense.service.GroupService;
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

    public BalanceController(BalanceService balanceService, GroupService groupService) {
        this.balanceService = balanceService;
        this.groupService = groupService;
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
}
