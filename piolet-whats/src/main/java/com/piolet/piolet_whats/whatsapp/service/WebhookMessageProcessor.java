
package com.piolet.piolet_whats.whatsapp.service;

import com.piolet.piolet_whats.ai.AiConversationService;
import com.piolet.piolet_whats.ai.AiProcessingException;
import com.piolet.piolet_whats.whatsapp.entity.WebhookMessage;
import com.piolet.piolet_whats.whatsapp.repository.WebhookMessageRepository;
import com.piolet.piolet_whats.order.OrderService;
import com.piolet.piolet_whats.order.CustomerOrder;
import com.piolet.piolet_whats.order.QuoteMessageParser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class WebhookMessageProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(WebhookMessageProcessor.class);

    private static final String AUDIO_ERROR_MESSAGE =
            "Je n'ai pas bien compris votre message vocal. "
                    + "Pouvez-vous le répéter ou écrire votre demande par message texte ?";

    private final WebhookMessageRepository messageRepository;
    private final WhatsAppClient whatsAppClient;
    private final AudioTranscriptionService audioTranscriptionService;
    private final OrderService orderService;
    private final QuoteMessageParser quoteMessageParser;
    private final AiConversationService aiConversationService;

    public WebhookMessageProcessor(
            WebhookMessageRepository messageRepository,
            WhatsAppClient whatsAppClient,
            AudioTranscriptionService audioTranscriptionService,
            OrderService orderService,
            QuoteMessageParser quoteMessageParser,
            AiConversationService aiConversationService
    ) {
        this.messageRepository = messageRepository;
        this.whatsAppClient = whatsAppClient;
        this.audioTranscriptionService = audioTranscriptionService;
        this.orderService = orderService;
        this.quoteMessageParser = quoteMessageParser;
        this.aiConversationService = aiConversationService;
    }

    @Async
    public void processMessage(Long messageId) {

        log.info("PROCESSOR DÉMARRÉ POUR ID = {}", messageId);

        WebhookMessage message = messageRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message introuvable")
                );

        try {
            message.markProcessing();
            messageRepository.save(message);

            String customerPhone = message.getSender();
            String receivedText;

            if ("AUDIO".equalsIgnoreCase(message.getMessageType())) {

                log.info("Message audio détecté : {}", message.getWhatsappMessageId());

                byte[] audio = whatsAppClient.downloadAudio(
                        message.getMediaId()
                );

                receivedText = audioTranscriptionService.transcribe(audio);

                log.info("Transcription audio terminée pour {}", customerPhone);

            } else if ("TEXT".equalsIgnoreCase(message.getMessageType())) {

                receivedText = message.getMessageText();

            } else {

                receivedText = AUDIO_ERROR_MESSAGE;
            }

            String reply;

            if (AUDIO_ERROR_MESSAGE.equals(receivedText)) {
                reply = AUDIO_ERROR_MESSAGE;
            } else {
                reply = buildReply(customerPhone, receivedText);
            }

            var response = whatsAppClient.sendTextMessage(
                    customerPhone,
                    reply
            );

            if (response == null
                    || response.messages() == null
                    || response.messages().isEmpty()) {
                throw new IllegalStateException(
                        "Meta n'a retourné aucun identifiant de message."
                );
            }

            String sentMessageId = response.messages().get(0).id();

            log.info("Réponse WhatsApp acceptée par Meta : {}", sentMessageId);

            message.markProcessed();
            messageRepository.save(message);

        } catch (Exception exception) {

            log.error(
                    "ÉCHEC DU TRAITEMENT DU MESSAGE {} : {}",
                    message.getWhatsappMessageId(),
                    exception.getMessage(),
                    exception
            );

            try {
                whatsAppClient.sendTextMessage(
                        message.getSender(),
                        AUDIO_ERROR_MESSAGE
                );
            } catch (Exception sendException) {
                log.error("Impossible d'envoyer le message d'erreur : {}",
                        sendException.getMessage());
            }

            message.markFailed();
            messageRepository.save(message);
        }
    }

    private String buildReply(String customerPhone, String receivedText) {

        // 1. Annulation : règle Java stricte.
        if (quoteMessageParser.isCancelMessage(receivedText)) {
            try {
                return orderService.cancelActiveQuote(customerPhone);
            } catch (IllegalArgumentException exception) {
                return exception.getMessage();
            }
        }

        // 2. Validation : règle Java stricte.
        Integer quoteNumber =
                quoteMessageParser.extractQuoteNumber(receivedText);

        if (quoteNumber != null) {
            try {
                CustomerOrder order = orderService.confirmQuote(
                        customerPhone,
                        quoteNumber
                );

                return "Votre commande est confirmée !\n\n"
                        + "Devis : " + quoteNumber + "\n"
                        + "Produit : " + order.getProductName() + "\n"
                        + "Référence : " + order.getProductCode() + "\n"
                        + "Quantité : " + order.getQuantity() + "\n"
                        + "Prix unitaire : " + order.getUnitPrice() + "\n"
                        + "Total : " + order.getTotalPrice();

            } catch (IllegalArgumentException exception) {
                return exception.getMessage();
            }
        }

        // 3. Réponse vague : ne jamais confirmer automatiquement.
        if (receivedText != null
                && receivedText.trim().equalsIgnoreCase("oui")) {
            return "Pour confirmer votre commande, veuillez écrire exactement : "
                    + "Je valide le devis [numéro].";
        }

        // 4. Compréhension du message avec Gemini.
        try {
            return aiConversationService.process(
                    customerPhone,
                    receivedText
            );
        } catch (AiProcessingException exception) {
            log.error("Erreur de compréhension IA : {}", exception.getMessage());

            return "Désolé, je ne peux pas traiter votre demande actuellement. "
                    + "Veuillez réessayer dans quelques instants.";
        }
    }
}
