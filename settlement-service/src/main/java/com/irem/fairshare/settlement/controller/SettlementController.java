package com.irem.fairshare.settlement.controller;

import com.irem.fairshare.settlement.dto.CreateSettlementRequest;
import com.irem.fairshare.settlement.dto.RejectRequest;
import com.irem.fairshare.settlement.dto.SettlementResponse;
import com.irem.fairshare.settlement.service.SettlementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping("/api/groups/{groupId}/settlements")
    @ResponseStatus(HttpStatus.CREATED)
    public SettlementResponse create(@PathVariable UUID groupId,
                                     @Valid @RequestBody CreateSettlementRequest request) {
        return settlementService.create(groupId, request);
    }

    @GetMapping("/api/groups/{groupId}/settlements")
    public List<SettlementResponse> list(@PathVariable UUID groupId) {
        return settlementService.list(groupId);
    }

    @GetMapping("/api/settlements/{id}")
    public SettlementResponse get(@PathVariable UUID id) {
        return settlementService.get(id);
    }

    /** The payee confirms; {@code userId} identifies who acted. */
    @PostMapping("/api/settlements/{id}/confirm")
    public SettlementResponse confirm(@PathVariable UUID id, @RequestParam UUID userId) {
        return settlementService.confirm(id, userId);
    }

    @PostMapping("/api/settlements/{id}/reject")
    public SettlementResponse reject(@PathVariable UUID id, @RequestParam UUID userId,
                                     @RequestBody(required = false) RejectRequest body) {
        String reason = body == null ? "no reason given" : body.reasonOrDefault();
        return settlementService.reject(id, userId, reason);
    }
}
