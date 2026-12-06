CREATE TABLE IF NOT EXISTS conversation_unread (
    user_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    unread_count INTEGER NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, sender_id)
);

CREATE INDEX IF NOT EXISTS idx_conversation_unread_user ON conversation_unread (user_id);
