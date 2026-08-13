CREATE TABLE settlements (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id        UUID NOT NULL,
    from_user_id    UUID NOT NULL,
    to_user_id      UUID NOT NULL,
    amount          NUMERIC(12,2) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
        -- PENDING -> CONFIRMED (terminal, balance reduced by expense-service)
        -- PENDING -> REJECTED / EXPIRED (terminal)
    requested_at    TIMESTAMP NOT NULL DEFAULT now(),
    responded_at    TIMESTAMP,
    completed_at    TIMESTAMP,
    expires_at      TIMESTAMP NOT NULL
);

-- At most one active (PENDING) settlement per debtor/creditor pair within a group.
CREATE UNIQUE INDEX idx_settlement_active
    ON settlements(group_id, from_user_id, to_user_id)
    WHERE status = 'PENDING';

CREATE INDEX idx_settlement_pending_expiry
    ON settlements(status, expires_at);

CREATE TABLE settlement_outbox (
    id              BIGSERIAL PRIMARY KEY,
    event_type      VARCHAR(100) NOT NULL,
    payload         TEXT NOT NULL,
    published       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_settlement_outbox_unpublished
    ON settlement_outbox(published, created_at) WHERE NOT published;
