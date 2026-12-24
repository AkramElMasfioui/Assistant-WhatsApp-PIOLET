
package com.piolet.piolet_whats.ai;

import org.springframework.stereotype.Component;

@Component
public class ContextResolver {

    public ParsedMessage merge(
            ParsedMessage previous,
            ParsedMessage current
    ) {
        if (current == null) {
            return previous;
        }

        if (previous == null) {
            return current;
        }

        return new ParsedMessage(
                current.intention() == ParsedMessage.Intent.AUTRE
                        ? previous.intention()
                        : current.intention(),

                current.productCode() != null
                        ? current.productCode()
                        : previous.productCode(),

                current.surface() != null
                        ? current.surface()
                        : previous.surface(),

                current.quantity() != null
                        ? current.quantity()
                        : previous.quantity(),

                current.quoteNumber() != null
                        ? current.quoteNumber()
                        : previous.quoteNumber()
        );
    }
}
