ALTER TABLE outbox
    RENAME COLUMN event_type TO message_type;

ALTER TABLE outbox
    ADD COLUMN message_kind VARCHAR(50) NOT NULL DEFAULT 'event';

ALTER TABLE outbox
    ALTER COLUMN message_kind DROP DEFAULT;

ALTER TABLE outbox
    ADD COLUMN causation_id UUID;

ALTER TABLE outbox
    ADD CONSTRAINT chk_outbox_message_kind
        CHECK (message_kind IN ('event', 'command'));

CREATE INDEX idx_outbox_message_kind
    ON outbox (message_kind, status, next_attempt_at, created_at);
