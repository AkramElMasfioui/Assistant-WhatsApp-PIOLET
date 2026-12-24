
package com.piolet.piolet_whats.order;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class QuoteMessageParser {

    private static final Pattern CONFIRM_PATTERN = Pattern.compile(
            "^Je valide le devis ([1-9][0-9]*)$",
            Pattern.CASE_INSENSITIVE
    );

    public Integer extractQuoteNumber(String message) {

        if (message == null || message.isBlank()) {
            return null;
        }

        String normalizedMessage = message.trim();

        Matcher matcher = CONFIRM_PATTERN.matcher(normalizedMessage);

        if (matcher.matches()) {
            return Integer.parseInt(matcher.group(1));
        }

        return null;
    }

    public boolean isCancelMessage(String message) {
        return message != null
                && message.trim().equalsIgnoreCase("Annuler");
    }
}
