
package com.piolet.piolet_whats.ai;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class ConversationContext {

    private final ConcurrentMap<String, ParsedMessage> contexts =
            new ConcurrentHashMap<>();

    public void save(String phone, ParsedMessage message) {
        if (phone == null || phone.isBlank() || message == null) {
            throw new IllegalArgumentException(
                    "Téléphone ou contexte invalide."
            );
        }

        contexts.put(phone, message);
    }

    public ParsedMessage get(String phone) {
        return contexts.get(phone);
    }

    public void remove(String phone) {
        contexts.remove(phone);
    }
}
