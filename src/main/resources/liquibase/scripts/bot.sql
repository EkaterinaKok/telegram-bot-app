-- liquibase formatted sql

-- changeset koksharova:1
CREATE TABLE IF NOT EXISTS notification_task (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL,
    text_message TEXT NOT NULL,
    time_reminder TIMESTAMP NOT NULL,
    is_sent BOOLEAN DEFAULT FALSE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Создаём индекс по дате напоминания для быстрого поиска задач
CREATE INDEX IF NOT EXISTS idx_time_reminder ON notification_task(time_reminder);

-- Создаём индекс по chat_id для быстрого поиска задач пользователя
CREATE INDEX IF NOT EXISTS idx_chat_id ON notification_task(chat_id);