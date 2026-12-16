CREATE TABLE audit_records (
    id                  UUID PRIMARY KEY,
    event_id            UUID NOT NULL UNIQUE,
    event_type          VARCHAR(80) NOT NULL,
    event_version       INTEGER,
    source              VARCHAR(80) NOT NULL,
    aggregate_type      VARCHAR(50),
    aggregate_id        UUID,
    actor_user_id       UUID,
    actor_role          VARCHAR(30),
    action              VARCHAR(100) NOT NULL,
    description         TEXT,
    old_value           TEXT,
    new_value           TEXT,
    payload             JSONB,
    correlation_id      VARCHAR(100),
    ip_address          VARCHAR(50),
    user_agent          VARCHAR(500),
    occurred_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    recorded_at         TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX idx_audit_event_id ON audit_records(event_id);
CREATE INDEX idx_audit_aggregate ON audit_records(aggregate_type, aggregate_id);
CREATE INDEX idx_audit_event_type ON audit_records(event_type);
CREATE INDEX idx_audit_occurred ON audit_records(occurred_at);
CREATE INDEX idx_audit_correlation ON audit_records(correlation_id);
CREATE INDEX idx_audit_actor ON audit_records(actor_user_id);
