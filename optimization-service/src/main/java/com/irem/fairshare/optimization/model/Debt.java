package com.irem.fairshare.optimization.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** A single directed debt: {@code from} owes {@code to} {@code amount}. */
public record Debt(
        @NotBlank String from,
        @NotBlank String to,
        @NotNull @Positive BigDecimal amount
) {
}
