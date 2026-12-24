ALTER TABLE webhook_messages
    ADD COLUMN message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT';

ALTER TABLE webhook_messages
    ADD COLUMN media_id VARCHAR(255);

ALTER TABLE webhook_messages
    ADD COLUMN mime_type VARCHAR(100);