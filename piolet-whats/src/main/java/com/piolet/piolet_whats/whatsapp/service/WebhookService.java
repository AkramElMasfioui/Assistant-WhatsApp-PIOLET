
package com.piolet.piolet_whats.whatsapp.service;

import com.piolet.piolet_whats.whatsapp.repository.WebhookMessageRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.Locale;

@Service
public class WebhookService {

    private static final Logger log =
            LoggerFactory.getLogger(WebhookService.class);

    private final WebhookMessageRepository messageRepository;
    private final ApplicationEventPublisher eventPublisher;

    public WebhookService(
            WebhookMessageRepository messageRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.messageRepository = messageRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void process(JsonNode payload) {

        JsonNode entries = payload.path("entry");

        for (JsonNode entry : entries) {
            for (JsonNode change : entry.path("changes")) {

                JsonNode messages = change.path("value").path("messages");

                for (JsonNode message : messages) {

                    String messageId = message.path("id").asText(null);
                    String sender = message.path("from").asText(null);

                    if (messageId == null || sender == null) {
                        log.warn("Message ignoré : ID ou expéditeur absent.");
                        continue;
                    }

                    String messageText =
                            message.path("text").path("body").asText(null);

                    String rawMessageType = message.path("type").asText("text");
                    if (rawMessageType.isBlank()) {
                        rawMessageType = "text";
                    }
                    JsonNode media = message.path(rawMessageType);
                    String messageType = rawMessageType.toUpperCase(Locale.ROOT);
                    String mediaId = media.path("id").asText(null);
                    String mimeType = media.path("mime_type").asText(null);

                    Instant receivedAt = parseTimestamp(
                            message.path("timestamp").asText(null)
                    );

                    // Enregistrer uniquement si le message est nouveau
                    int inserted = messageRepository.insertIfNotExists(
                            messageId,
                            sender,
                            messageText,
                            messageType,
                            mediaId,
                            mimeType,
                            receivedAt
                    );

                    if (inserted == 0) {
                        log.info("Message déjà reçu, ignoré : {}", messageId);
                        continue;
                    }

                    var savedMessage = messageRepository
                            .findByWhatsappMessageId(messageId)
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Message enregistré mais introuvable."
                                    )
                            );

                    log.info(
                            "MESSAGE ENREGISTRÉ ID = {}",
                            savedMessage.getId()
                    );

                    // Déclencher le traitement après le commit
                    eventPublisher.publishEvent(
                            new WebhookMessageReceivedEvent(savedMessage.getId())
                    );
                }
            }
        }
    }

    private Instant parseTimestamp(String timestamp) {

        if (timestamp == null || timestamp.isBlank()) {
            return Instant.now();
        }

        try {
            return Instant.ofEpochSecond(Long.parseLong(timestamp));
        } catch (NumberFormatException exception) {
            log.warn("Timestamp invalide, utilisation de l'heure actuelle.");
            return Instant.now();
        }
    }
}
