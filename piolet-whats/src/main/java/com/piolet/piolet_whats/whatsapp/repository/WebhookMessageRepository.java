
package com.piolet.piolet_whats.whatsapp.repository;

import com.piolet.piolet_whats.whatsapp.entity.WebhookMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface WebhookMessageRepository
        extends JpaRepository<WebhookMessage, Long> {

    boolean existsByWhatsappMessageId(String whatsappMessageId);

    Optional<WebhookMessage> findByWhatsappMessageId(String whatsappMessageId);

    @Modifying
    @Query(value = """
        INSERT INTO webhook_messages (
            whatsapp_message_id,
            sender,
            message_text,
            message_type,
            media_id,
            mime_type,
            received_at,
            status
        )
        VALUES (
            :messageId,
            :sender,
            :messageText,
            :messageType,
            :mediaId,
            :mimeType,
            :receivedAt,
            'RECEIVED'
        )
        ON CONFLICT (whatsapp_message_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfNotExists(
            @Param("messageId") String messageId,
            @Param("sender") String sender,
            @Param("messageText") String messageText,
            @Param("messageType") String messageType,
            @Param("mediaId") String mediaId,
            @Param("mimeType") String mimeType,
            @Param("receivedAt") Instant receivedAt
    );
}
