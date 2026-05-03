CREATE TYPE message_status AS ENUM ('SENT', 'READ');

CREATE TABLE messages (
                          id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          chat_id    UUID NOT NULL REFERENCES chats(id) ON DELETE CASCADE,
                          sender_id  UUID NOT NULL,
                          content    TEXT NOT NULL,
                          status     message_status NOT NULL DEFAULT 'SENT',
                          sent_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_messages_chat_id ON messages(chat_id);
CREATE INDEX idx_messages_sent_at ON messages(chat_id, sent_at DESC);