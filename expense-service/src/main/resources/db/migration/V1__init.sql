CREATE TABLE groups (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(100) NOT NULL,
    currency        VARCHAR(3) NOT NULL DEFAULT 'TRY',
    created_by      UUID NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE group_members (
    group_id        UUID NOT NULL REFERENCES groups(id),
    user_id         UUID NOT NULL,
    display_name    VARCHAR(50) NOT NULL,
    joined_at       TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (group_id, user_id)
);

CREATE TABLE expenses (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id        UUID NOT NULL REFERENCES groups(id),
    payer_id        UUID NOT NULL,
    amount          NUMERIC(12,2) NOT NULL,
    description     VARCHAR(200) NOT NULL,
    split_type      VARCHAR(20) NOT NULL DEFAULT 'EQUAL',
    category        VARCHAR(50),
    deleted         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE expense_shares (
    expense_id      UUID NOT NULL REFERENCES expenses(id),
    user_id         UUID NOT NULL,
    share_amount    NUMERIC(12,2) NOT NULL,
    PRIMARY KEY (expense_id, user_id)
);

-- Directed pairwise balances: from_user owes to_user `amount` within the group.
CREATE TABLE balances (
    group_id        UUID NOT NULL,
    from_user_id    UUID NOT NULL,
    to_user_id      UUID NOT NULL,
    amount          NUMERIC(12,2) NOT NULL DEFAULT 0,
    updated_at      TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (group_id, from_user_id, to_user_id)
);

-- Transactional outbox: events written in the same TX as the state change,
-- relayed to Kafka asynchronously (ack-before-publish).
CREATE TABLE outbox (
    id              BIGSERIAL PRIMARY KEY,
    event_type      VARCHAR(100) NOT NULL,
    payload         TEXT NOT NULL,
    published       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

-- Idempotency guard for the settlement-events consumer.
CREATE TABLE processed_settlements (
    settlement_id   UUID PRIMARY KEY,
    processed_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_outbox_unpublished ON outbox(published, created_at) WHERE NOT published;
CREATE INDEX idx_expenses_group ON expenses(group_id, created_at DESC);
CREATE INDEX idx_balances_group ON balances(group_id);
