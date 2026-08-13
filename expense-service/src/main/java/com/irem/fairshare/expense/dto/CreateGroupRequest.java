package com.irem.fairshare.expense.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateGroupRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(min = 3, max = 3) String currency,
        @NotNull UUID createdBy,
        @NotBlank @Size(max = 50) String createdByDisplayName
) {
    public String currencyOrDefault() {
        return (currency == null || currency.isBlank()) ? "TRY" : currency.toUpperCase();
    }
}
