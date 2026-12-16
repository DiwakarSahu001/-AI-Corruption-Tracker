CREATE TABLE metric_counters (
    id              BIGSERIAL PRIMARY KEY,
    metric_key      VARCHAR(80) NOT NULL,
    dimension_key   VARCHAR(120) NOT NULL,
    period_key      VARCHAR(40) NOT NULL,
    count_value     BIGINT NOT NULL DEFAULT 0,
    updated_at      TIMESTAMP WITH TIME ZONE,
    UNIQUE(metric_key, dimension_key, period_key)
);
CREATE INDEX idx_metric_key ON metric_counters(metric_key);
CREATE INDEX idx_metric_period ON metric_counters(period_key);

CREATE TABLE processed_analytics_events (
    id              UUID PRIMARY KEY,
    event_id        UUID NOT NULL UNIQUE,
    event_type      VARCHAR(80),
    processed_at    TIMESTAMP WITH TIME ZONE NOT NULL
);
