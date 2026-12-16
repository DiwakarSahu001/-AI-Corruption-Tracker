CREATE TABLE duplicate_detections (
    id                  UUID PRIMARY KEY,
    complaint_id        UUID NOT NULL,
    processing_status   VARCHAR(40) NOT NULL,
    candidate_count     INTEGER,
    detection_model     VARCHAR(100),
    processed_at        TIMESTAMP WITH TIME ZONE,
    failure_reason      VARCHAR(500),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_dd_complaint ON duplicate_detections(complaint_id);

CREATE TABLE duplicate_candidates (
    id                      UUID PRIMARY KEY,
    detection_id            UUID NOT NULL,
    source_complaint_id     UUID NOT NULL,
    candidate_complaint_id  UUID NOT NULL,
    semantic_similarity     DOUBLE PRECISION,
    final_similarity_score  DOUBLE PRECISION,
    similarity_level        VARCHAR(30),
    evaluation_metadata     TEXT,
    review_status           VARCHAR(40),
    reviewed_by             UUID,
    reviewed_at             TIMESTAMP WITH TIME ZONE,
    review_comment          VARCHAR(1000),
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE(detection_id, candidate_complaint_id)
);
CREATE INDEX idx_dc_detection ON duplicate_candidates(detection_id);
CREATE INDEX idx_dc_review ON duplicate_candidates(review_status);

CREATE TABLE processed_duplicate_events (
    id                  UUID PRIMARY KEY,
    event_id            UUID NOT NULL UNIQUE,
    complaint_id        UUID,
    processing_status   VARCHAR(40),
    processed_at        TIMESTAMP WITH TIME ZONE NOT NULL
);
