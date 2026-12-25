
package com.piolet.piolet_whats.ai;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ParsedMessageValidator {

    private static final Set<String> VALID_PRODUCTS =
            Set.of("STD", "HYD", "MINI");

    public ParsedMessage validate(ParsedMessage message) {

        if (message == null || message.intention() == null) {
            throw new IllegalArgumentException(
                    "Réponse IA invalide."
            );
        }

        if (message.productCode() != null) {
            String code = message.productCode()
                    .trim()
                    .toUpperCase();

            if (!VALID_PRODUCTS.contains(code)) {
                throw new IllegalArgumentException(
                        "Code produit inconnu."
                );
            }

            message = new ParsedMessage(
                    message.intention(),
                    code,
                    message.surface(),
                    message.quantity(),
                    message.quoteNumber()
            );
        }

        if (message.surface() != null
                && message.surface() <= 0) {
            throw new IllegalArgumentException(
                    "La surface doit être positive."
            );
        }

        if (message.quantity() != null
                && message.quantity() <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être positive."
            );
        }

        if (message.quoteNumber() != null
                && message.quoteNumber() <= 0) {
            throw new IllegalArgumentException(
                    "Le numéro du devis doit être positif."
            );
        }

        if (message.intention() == ParsedMessage.Intent.VALIDER
                && message.quoteNumber() == null) {
            throw new IllegalArgumentException(
                    "Le numéro du devis est obligatoire pour valider."
            );
        }

        return message;
    }
}
