package com.irem.fairshare.optimization.model;

import java.math.BigDecimal;

/** A recommended payment: {@code from} pays {@code to} {@code amount}. */
public record Transfer(String from, String to, BigDecimal amount) {
}
