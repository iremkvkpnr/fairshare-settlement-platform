package com.irem.fairshare.settlement.dto;

/** Optional reason supplied when the payee rejects a settlement. */
public record RejectRequest(String reason) {

    public String reasonOrDefault() {
        return (reason == null || reason.isBlank()) ? "no reason given" : reason;
    }
}
