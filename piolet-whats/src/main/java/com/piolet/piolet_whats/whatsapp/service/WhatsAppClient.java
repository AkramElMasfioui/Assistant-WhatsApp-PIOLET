package com.piolet.piolet_whats.whatsapp.service;

import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageRequest;
import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class WhatsAppClient {

    private final RestClient restClient;
    private final String apiVersion;
    private final String phoneNumberId;
    private final String accessToken;

    public WhatsAppClient(
            RestClient whatsAppRestClient,
            @Value("${whatsapp.api.version}") String apiVersion,
            @Value("${whatsapp.phone-number-id:}") String phoneNumberId,
            @Value("${whatsapp.api.access-token:}") String accessToken) {
        this.restClient = whatsAppRestClient;
        this.apiVersion = apiVersion;
        this.phoneNumberId = phoneNumberId;
        this.accessToken = accessToken;
    }

    public WhatsAppMessageResponse sendTextMessage(String recipient, String body) {
        if (accessToken.isBlank() || phoneNumberId.isBlank()) {
            throw new IllegalStateException("WhatsApp access token and phone number ID must be configured");
        }

        return restClient.post()
                .uri("/{version}/{phoneNumberId}/messages", apiVersion, phoneNumberId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(WhatsAppMessageRequest.text(recipient, body))
                .retrieve()
                .body(WhatsAppMessageResponse.class);
    }
}
