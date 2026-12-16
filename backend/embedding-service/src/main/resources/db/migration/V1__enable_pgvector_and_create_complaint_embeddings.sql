CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE complaint_embeddings (
    id                      UUID PRIMARY KEY,
    complaint_id            UUID NOT NULL,
    source_text             TEXT NOT NULL,
    content_hash            VARCHAR(64) NOT NULL,
    embedding               vector(768),
    embedding_model         VARCHAR(100) NOT NULL,
    embedding_dimensions    INTEGER NOT NULL,
    content_type            VARCHAR(50),
    metadata                TEXT,
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_emb_complaint_id ON complaint_embeddings(complaint_id);
CREATE INDEX idx_emb_content_hash ON complaint_embeddings(content_hash);
CREATE INDEX idx_emb_active ON complaint_embeddings(active);
CREATE UNIQUE INDEX idx_emb_complaint_active ON complaint_embeddings(complaint_id) WHERE active = TRUE;

-- HNSW index for cosine distance (created after some data in production; safe to create empty)
CREATE INDEX IF NOT EXISTS idx_emb_vector_hnsw
    ON complaint_embeddings USING hnsw (embedding vector_cosine_ops);
