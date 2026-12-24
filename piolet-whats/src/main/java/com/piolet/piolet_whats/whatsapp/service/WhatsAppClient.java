
package com.piolet.piolet_whats.whatsapp.service;

import tools.jackson.databind.JsonNode;
import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageRequest;
import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;

@Service
public class WhatsAppClient {

    private static final int MAX_AUDIO_SIZE = 16 * 1024 * 1024;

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

    public WhatsAppMessageResponse sendTextMessage(
            String recipient,
            String body) {

        checkConfiguration();

        return restClient.post()
                .uri("/{version}/{phoneNumberId}/messages",
                        apiVersion, phoneNumberId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(WhatsAppMessageRequest.text(recipient, body))
                .retrieve()
                .body(WhatsAppMessageResponse.class);
    }

    public byte[] downloadAudio(String mediaId) {

        checkConfiguration();

        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException("Identifiant audio manquant.");
        }

        // 1. Récupérer l'URL du fichier audio auprès de Meta.
        JsonNode metadata = restClient.get()
                .uri("/{version}/{mediaId}", apiVersion, mediaId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);

        if (metadata == null || metadata.get("url") == null) {
            throw new IllegalStateException(
                    "Meta n'a pas fourni l'URL du fichier audio.");
        }

        String downloadUrl = metadata.get("url").asText();

        // 2. Vérifier que l'URL provient d'un domaine Meta autorisé.
        URI uri = URI.create(downloadUrl);
        String host = uri.getHost();

        if (!"https".equalsIgnoreCase(uri.getScheme())
                || host == null
                || !(host.equals("facebook.com")
                || host.endsWith(".facebook.com")
                || host.endsWith(".fbsbx.com")
                || host.endsWith(".fbcdn.net"))) {

            throw new IllegalStateException(
                    "URL de téléchargement audio non autorisée.");
        }

        // 3. Télécharger les données audio.
        byte[] audio = restClient.get()
                .uri(uri)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(byte[].class);

        if (audio == null || audio.length == 0) {
            throw new IllegalStateException("Le fichier audio est vide.");
        }

        if (audio.length > MAX_AUDIO_SIZE) {
            throw new IllegalArgumentException(
                    "Le fichier audio dépasse la limite de 16 Mo.");
        }

        return audio;
    }

    private void checkConfiguration() {
        if (accessToken.isBlank() || phoneNumberId.isBlank()) {
            throw new IllegalStateException(
                    "WhatsApp access token and phone number ID must be configured.");
        }
    }
}
