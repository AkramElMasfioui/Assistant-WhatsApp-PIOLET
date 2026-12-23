package com.piolet.piolet_whats.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WhatsAppMessageRequest(
        @JsonProperty("messaging_product") String messagingProduct,
        String to,
        String type,
        Text text) {

    public static WhatsAppMessageRequest text(String recipient, String body) {
        return new WhatsAppMessageRequest("whatsapp", recipient, "text", new Text(body));
    }

    public record Text(String body) {
    }
}
