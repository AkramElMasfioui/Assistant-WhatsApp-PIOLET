
package com.piolet.piolet_whats.ai;

import org.springframework.stereotype.Component;

@Component
public class AmbiguityHandler {

    public String getClarificationQuestion(ParsedMessage message) {

        if (message == null || message.intention() == null) {
            return "Pouvez-vous préciser votre demande ?";
        }

        if (message.intention() == ParsedMessage.Intent.DEVIS
                || message.intention() == ParsedMessage.Intent.MODIFIER) {

            if (message.productCode() == null) {
                return "Quel produit souhaitez-vous : "
                        + "Standard (STD), Hydrofuge grand format (HYD) "
                        + "ou Hydrofuge compacte (MINI) ?";
            }

            if (message.surface() == null
                    && message.quantity() == null) {
                return "Quelle surface souhaitez-vous couvrir "
                        + "ou combien de plaques souhaitez-vous ?";
            }
        }

        if (message.intention() == ParsedMessage.Intent.VALIDER
                && message.quoteNumber() == null) {
            return "Quel numéro de devis souhaitez-vous valider ?";
        }

        return null;
    }
}
