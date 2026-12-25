
package com.piolet.piolet_whats.whatsapp.service;

import com.piolet.piolet_whats.ai.AiConversationService;
import com.piolet.piolet_whats.ai.AiProcessingException;
import com.piolet.piolet_whats.medical.service.IncomingMedicalPdfService;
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
    private final IncomingMedicalPdfService incomingMedicalPdfService;

    public WebhookMessageProcessor(
            WebhookMessageRepository messageRepository,
            WhatsAppClient whatsAppClient,
            AudioTranscriptionService audioTranscriptionService,
            OrderService orderService,
            QuoteMessageParser quoteMessageParser,
            AiConversationService aiConversationService,
            IncomingMedicalPdfService incomingMedicalPdfService
    ) {
        this.messageRepository = messageRepository;
        this.whatsAppClient = whatsAppClient;
        this.audioTranscriptionService = audioTranscriptionService;
        this.orderService = orderService;
        this.quoteMessageParser = quoteMessageParser;
        this.aiConversationService = aiConversationService;
        this.incomingMedicalPdfService = incomingMedicalPdfService;
    }

    @Async
    public void processMessage(Long messageId) {

        WebhookMessage message = messageRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message introuvable")
                );

        boolean medicalDocument =
                "DOCUMENT".equalsIgnoreCase(message.getMessageType());

        try {
            message.markProcessing();
            messageRepository.save(message);

            String customerPhone = message.getSender();

            // Traitement médical isolé : aucun appel à Gemini.
            if (medicalDocument) {

                String medicalReply;

                if (!"application/pdf".equalsIgnoreCase(message.getMimeType())) {
                    medicalReply = incomingMedicalPdfService.process(
                            message.getWhatsappMessageId(),
                            customerPhone,
                            null
                    );
                } else {
                    medicalReply = incomingMedicalPdfService.process(
                            message.getWhatsappMessageId(),
                            customerPhone,
                            message.getMediaId()
                    );
                }

                // Réponse au patient sans transmettre le document à l'IA.
                if (medicalReply != null && !medicalReply.isBlank()) {
                    whatsAppClient.sendTextMessage(
                            customerPhone,
                            medicalReply
                    );
                }

                message.markProcessed();
                messageRepository.save(message);
                return;
            }

            String receivedText;

            if ("AUDIO".equalsIgnoreCase(message.getMessageType())) {

                log.info("Message audio détecté : {}",
                        message.getWhatsappMessageId());

                byte[] audio = whatsAppClient.downloadAudio(
                        message.getMediaId()
                );

                receivedText = audioTranscriptionService.transcribe(audio);

                log.info("Transcription audio terminée.");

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
                    || response.messages().isEmpty()
                    || response.messages().get(0).id() == null
                    || response.messages().get(0).id().isBlank()) {
                throw new IllegalStateException(
                        "Meta n'a retourné aucun identifiant de message."
                );
            }

            message.markProcessed();
            messageRepository.save(message);

        } catch (Exception exception) {

            // Ne jamais journaliser le contenu ou les erreurs détaillées
            // d'un document médical.
            if (medicalDocument) {
                log.error("Échec du traitement médical du message {}",
                        message.getWhatsappMessageId());
            } else {
                log.error(
                        "Échec du traitement du message {} : {}",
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
                    log.error("Impossible d'envoyer le message d'erreur.");
                }
            }

            message.markFailed();
            messageRepository.save(message);
        }
    }

    private String buildReply(String customerPhone, String receivedText) {

        if (quoteMessageParser.isCancelMessage(receivedText)) {
            try {
                return orderService.cancelActiveQuote(customerPhone);
            } catch (IllegalArgumentException exception) {
                return exception.getMessage();
            }
        }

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

        if (receivedText != null
                && receivedText.trim().equalsIgnoreCase("oui")) {
            return "Pour confirmer votre commande, veuillez écrire exactement : "
                    + "Je valide le devis [numéro].";
        }

        try {
            return aiConversationService.process(
                    customerPhone,
                    receivedText
            );
        } catch (AiProcessingException exception) {
            log.error("Erreur de compréhension IA.");

            return "Désolé, je ne peux pas traiter votre demande actuellement. "
                    + "Veuillez réessayer dans quelques instants.";
        }
    }
}
