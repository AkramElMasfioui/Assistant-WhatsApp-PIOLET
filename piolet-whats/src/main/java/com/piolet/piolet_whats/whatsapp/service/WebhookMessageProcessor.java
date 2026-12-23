
package com.piolet.piolet_whats.whatsapp.service;

import com.piolet.piolet_whats.whatsapp.entity.WebhookMessage;
import com.piolet.piolet_whats.whatsapp.repository.WebhookMessageRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WebhookMessageProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(WebhookMessageProcessor.class);

    private final WebhookMessageRepository messageRepository;
    private final WhatsAppClient whatsAppClient;

    public WebhookMessageProcessor(
            WebhookMessageRepository messageRepository,
            WhatsAppClient whatsAppClient) {
        this.messageRepository = messageRepository;
        this.whatsAppClient = whatsAppClient;
    }

    @Async
    @Transactional
    public void processMessage(Long messageId) {

        log.info("PROCESSOR DÉMARRÉ POUR ID = {}", messageId);

        WebhookMessage message = messageRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message introuvable"));

        try {
            message.markProcessing();
            messageRepository.save(message);

            String reply =
                    "Bonjour ! Votre message a bien été reçu par PIOLET.";

            log.info("Envoi d'une réponse WhatsApp au numéro : {}",
                    message.getSender());

            var response = whatsAppClient.sendTextMessage(
                    message.getSender(),
                    reply
            );

            if (response == null ||
                    response.messages() == null ||
                    response.messages().isEmpty()) {
                throw new IllegalStateException(
                        "Meta n'a retourné aucun identifiant de message.");
            }

            String sentMessageId = response.messages().get(0).id();

            log.info("Réponse acceptée par Meta. ID : {}", sentMessageId);

            message.markProcessed();
            messageRepository.save(message);

        } catch (Exception exception) {
            message.markFailed();
            messageRepository.save(message);

            log.error(
                    "ÉCHEC ENVOI WHATSAPP pour le message {} : {}",
                    message.getWhatsappMessageId(),
                    exception.getMessage(),
                    exception
            );
        }
    }
}
