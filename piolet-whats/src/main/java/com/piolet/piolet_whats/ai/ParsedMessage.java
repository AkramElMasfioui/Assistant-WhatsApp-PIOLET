
package com.piolet.piolet_whats.ai;

public record ParsedMessage(
        Intent intention,
        String productCode,
        Double surface,
        Integer quantity,
        Integer quoteNumber
) {
    public enum Intent {
        DEVIS,
        MODIFIER,
        VALIDER,
        ANNULER,
        AUTRE
    }
}
