package com.irem.fairshare.expense.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AddMemberRequest(
        @NotNull UUID userId,
        @NotBlank @Size(max = 50) String displayName
) {
}
