CREATE TABLE investigation_conversations (
    id                  UUID PRIMARY KEY,
    user_id             UUID NOT NULL,
    title               VARCHAR(300),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    last_message_at     TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_rag_conv_user ON investigation_conversations(user_id);

CREATE TABLE investigation_messages (
    id                  UUID PRIMARY KEY,
    conversation_id     UUID NOT NULL,
    role                VARCHAR(20) NOT NULL,
    content             TEXT NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_rag_msg_conv ON investigation_messages(conversation_id);

CREATE TABLE investigation_message_sources (
    id                  UUID PRIMARY KEY,
    message_id          UUID NOT NULL,
    complaint_id        UUID NOT NULL,
    complaint_number    VARCHAR(30),
    relevance_score     DOUBLE PRECISION,
    title               VARCHAR(300)
);
CREATE INDEX idx_rag_src_msg ON investigation_message_sources(message_id);
