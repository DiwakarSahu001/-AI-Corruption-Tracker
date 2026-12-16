CREATE TABLE refresh_tokens (
    id              UUID PRIMARY KEY,
    token_hash      VARCHAR(128) NOT NULL UNIQUE,
    user_id         UUID NOT NULL REFERENCES users(id),
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_refresh_token_hash ON refresh_tokens(token_hash);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);
