CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE notifications
(
    id         UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL,
    type       VARCHAR(50) NOT NULL,
    payload    JSONB       NOT NULL,
    is_read    BOOLEAN     NOT NULL DEFAULT false,
    created_at TIMESTAMP   NOT NULL DEFAULT now()
);

-- Пользователь запрашивает свои непрочитанные — этот индекс делает запрос быстрым
CREATE INDEX idx_notifications_user_unread
    ON notifications (user_id, is_read)
    WHERE is_read = false;