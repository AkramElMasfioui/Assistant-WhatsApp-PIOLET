package com.piolet.piolet_whats.whatsapp.dto;

import java.util.List;

public record WhatsAppMessageResponse(List<Message> messages) {

    public record Message(String id) {
    }
}
