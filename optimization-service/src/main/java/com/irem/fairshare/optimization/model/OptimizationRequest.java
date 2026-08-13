package com.irem.fairshare.optimization.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OptimizationRequest(
        @NotNull @Valid List<Debt> debts
) {
}
