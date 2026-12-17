ALTER TABLE users
    ADD COLUMN status_changed_at  TIMESTAMP WITH TIME ZONE,
    ADD COLUMN status_deadline_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE users
    ADD CONSTRAINT chk_users_status_temporal_window
        CHECK (
            (status = 'active' AND status_deadline_at IS NULL)
            OR (
                status IN ('deactivated', 'banned', 'suspended')
                AND status_changed_at IS NOT NULL
                AND status_deadline_at IS NOT NULL
                AND status_deadline_at > status_changed_at
            )
        );

CREATE INDEX idx_users_status_deadline
    ON users (status, status_deadline_at)
    WHERE status_deadline_at IS NOT NULL;
