
package com.piolet.piolet_whats.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class MessageUnderstandingService {

    private final ChatClient chatClient;
    private final ParsedMessageValidator validator;
    private final CatalogTools catalogTools;

    public MessageUnderstandingService(
            ChatClient.Builder chatClientBuilder,
            ParsedMessageValidator validator,
            CatalogTools catalogTools
    ) {
        this.chatClient = chatClientBuilder.build();
        this.validator = validator;
        this.catalogTools = catalogTools;
    }

    public ParsedMessage understand(String message) {

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Le message client est vide."
            );
        }

        try {
            ParsedMessage parsed = chatClient.prompt()
                    .system("""
                            Tu es l'assistant commercial de PIOLET.

                            Identifie une intention :
                            DEVIS, MODIFIER, VALIDER, ANNULER, AUTRE.

                            Consulte le catalogue si nécessaire.
                            Codes : STD, HYD, MINI.

                            Extrais :
                            - productCode
                            - surface
                            - quantity
                            - quoteNumber

                            Si une information manque, retourne null.
                            Ne devine jamais.
                            Ne calcule aucun prix.
                            Ne réserve aucun produit.
                            Ne modifie aucun stock.
                            """)
                    .user(message)
                    .tools(catalogTools)
                    .call()
                    .entity(ParsedMessage.class);

            return validator.validate(parsed);

        } catch (Exception e) {
            throw new AiProcessingException(
                    "Impossible de comprendre le message pour le moment.",
                    e
            );
        }
    }
}
