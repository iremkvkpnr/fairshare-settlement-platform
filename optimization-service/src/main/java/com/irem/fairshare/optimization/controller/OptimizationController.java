package com.irem.fairshare.optimization.controller;

import com.irem.fairshare.optimization.model.Debt;
import com.irem.fairshare.optimization.model.OptimizationRequest;
import com.irem.fairshare.optimization.model.OptimizationResult;
import com.irem.fairshare.optimization.service.DebtOptimizationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/optimize")
public class OptimizationController {

    private final DebtOptimizationService service;

    public OptimizationController(DebtOptimizationService service) {
        this.service = service;
    }

    @PostMapping
    public OptimizationResult optimize(@Valid @RequestBody OptimizationRequest request) {
        return service.optimize(request);
    }

    /**
     * Cross-group optimization: multiple groups' debts are pooled and settled together,
     * which can cancel debts that span groups. Accepts a list of debt lists.
     */
    @PostMapping("/cross-group")
    public OptimizationResult optimizeCrossGroup(@Valid @RequestBody CrossGroupRequest request) {
        List<Debt> pooled = request.groups().stream().flatMap(List::stream).toList();
        return service.optimize(new OptimizationRequest(pooled));
    }

    public record CrossGroupRequest(@NotNull List<@Valid List<Debt>> groups) {
    }
}
