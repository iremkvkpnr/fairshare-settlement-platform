CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL,
    type            VARCHAR(50) NOT NULL,
    title           VARCHAR(200) NOT NULL,
    body            TEXT,
    is_read         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE notification_preferences (
    user_id         UUID PRIMARY KEY,
    expense_added   BOOLEAN NOT NULL DEFAULT TRUE,
    settlement_req  BOOLEAN NOT NULL DEFAULT TRUE,
    reminders       BOOLEAN NOT NULL DEFAULT TRUE
);

-- Reminders scheduled for a settlement; fired by a periodic job.
CREATE TABLE scheduled_reminders (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    settlement_id   UUID NOT NULL,
    user_id         UUID NOT NULL,
    title           VARCHAR(200) NOT NULL,
    body            TEXT,
    fire_at         TIMESTAMP NOT NULL,
    fired           BOOLEAN NOT NULL DEFAULT FALSE,
    cancelled       BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_reminders_pending ON scheduled_reminders(fire_at) WHERE NOT fired AND NOT cancelled;
CREATE INDEX idx_reminders_settlement ON scheduled_reminders(settlement_id);
CREATE INDEX idx_notifications_user ON notifications(user_id, created_at DESC);
