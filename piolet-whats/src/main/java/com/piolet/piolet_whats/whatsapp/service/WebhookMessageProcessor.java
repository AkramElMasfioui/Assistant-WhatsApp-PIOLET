
package com.piolet.piolet_whats.whatsapp.service;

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

    private final WebhookMessageRepository messageRepository;
    private final WhatsAppClient whatsAppClient;
    private final OrderService orderService;
    private final QuoteMessageParser quoteMessageParser;

    public WebhookMessageProcessor(
            WebhookMessageRepository messageRepository,
            WhatsAppClient whatsAppClient,
            OrderService orderService,
            QuoteMessageParser quoteMessageParser
    ) {
        this.messageRepository = messageRepository;
        this.whatsAppClient = whatsAppClient;
        this.orderService = orderService;
        this.quoteMessageParser = quoteMessageParser;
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
            String receivedText = message.getMessageText();

            String reply = buildReply(customerPhone, receivedText);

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

            message.markFailed();
            messageRepository.save(message);

            log.error(
                    "ÉCHEC DU TRAITEMENT DU MESSAGE {} : {}",
                    message.getWhatsappMessageId(),
                    exception.getMessage(),
                    exception
            );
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

        return "Bonjour ! Votre message a bien été reçu par PIOLET.\n"
                + "Pour confirmer un devis, écrivez : "
                + "Je valide le devis [numéro].\n"
                + "Pour annuler le devis actif, écrivez : Annuler.";
    }
}
