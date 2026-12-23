ALTER TABLE webhook_messages
    ALTER COLUMN whatsapp_message_id SET NOT NULL;

ALTER TABLE webhook_messages
    ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT 'RECEIVED';
