package com.piolet.piolet_whats.whatsapp.repository;

import com.piolet.piolet_whats.whatsapp.entity.WebhookMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookMessageRepository extends JpaRepository<WebhookMessage, Long> {

    boolean existsByWhatsappMessageId(String whatsappMessageId);
}
