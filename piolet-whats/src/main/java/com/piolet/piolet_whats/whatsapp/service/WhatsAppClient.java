
package com.piolet.piolet_whats.whatsapp.service;

import tools.jackson.databind.JsonNode;
import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageRequest;
import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.Map;

@Service
public class WhatsAppClient {

    private static final int MAX_AUDIO_SIZE = 16 * 1024 * 1024;
    private static final long MAX_PDF_SIZE = 10L * 1024 * 1024;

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

        JsonNode metadata = restClient.get()
                .uri("/{version}/{mediaId}", apiVersion, mediaId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);

        if (metadata == null || metadata.get("url") == null) {
            throw new IllegalStateException(
                    "Meta n'a pas fourni l'URL du fichier audio.");
        }

        URI uri = URI.create(metadata.get("url").asText());
        String host = uri.getHost();

        if (!isAllowedMetaUrl(uri, host)) {
            throw new IllegalStateException(
                    "URL de téléchargement audio non autorisée.");
        }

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

    public byte[] downloadPdf(String mediaId) {

        checkConfiguration();

        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException("Identifiant PDF manquant.");
        }

        // 1. Récupérer les métadonnées du document.
        JsonNode metadata = restClient.get()
                .uri("/{version}/{mediaId}", apiVersion, mediaId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);

        if (metadata == null
                || metadata.get("url") == null
                || metadata.get("mime_type") == null
                || metadata.get("file_size") == null) {
            throw new IllegalStateException("Métadonnées PDF invalides.");
        }

        // 2. Vérifier le type MIME et la taille annoncée.
        String mimeType = metadata.get("mime_type").asText();
        long fileSize = metadata.get("file_size").asLong(-1);

        if (!"application/pdf".equalsIgnoreCase(mimeType)) {
            throw new IllegalArgumentException(
                    "Le document reçu n'est pas un PDF.");
        }

        if (fileSize <= 0 || fileSize > MAX_PDF_SIZE) {
            throw new IllegalArgumentException(
                    "PDF vide ou supérieur à 10 Mo.");
        }

        // 3. Vérifier l'URL de téléchargement.
        URI uri = URI.create(metadata.get("url").asText());

        if (!isAllowedMetaUrl(uri, uri.getHost())) {
            throw new IllegalStateException("URL PDF non autorisée.");
        }

        // 4. Télécharger le fichier.
        byte[] pdf = restClient.get()
                .uri(uri)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(byte[].class);

        // 5. Vérifier la taille et la signature réelle du PDF.
        if (pdf == null || pdf.length < 5 || pdf.length > MAX_PDF_SIZE) {
            throw new IllegalArgumentException("Fichier PDF invalide.");
        }

        if (pdf[0] != '%'
                || pdf[1] != 'P'
                || pdf[2] != 'D'
                || pdf[3] != 'F'
                || pdf[4] != '-') {
            throw new IllegalArgumentException("Signature PDF invalide.");
        }

        return pdf;
    }

    private boolean isAllowedMetaUrl(URI uri, String host) {

        return "https".equalsIgnoreCase(uri.getScheme())
                && host != null
                && (uri.getPort() == -1 || uri.getPort() == 443)
                && uri.getRawUserInfo() == null
                && uri.getFragment() == null
                && (host.equals("facebook.com")
                || host.endsWith(".facebook.com")
                || host.endsWith(".fbsbx.com")
                || host.endsWith(".fbcdn.net"));
    }

    public WhatsAppMessageResponse sendPdfDocument(
            String recipient,
            String medicalPhoneNumberId,
            byte[] pdf,
            String filename) {

        checkConfiguration();

        if (medicalPhoneNumberId == null || medicalPhoneNumberId.isBlank()) {
            throw new IllegalArgumentException("Phone Number ID manquant.");
        }

        if (recipient == null
                || !recipient.matches("^\\+[1-9]\\d{7,14}$")) {
            throw new IllegalArgumentException("Numéro du patient invalide.");
        }

        if (pdf == null || pdf.length == 0 || pdf.length > MAX_PDF_SIZE) {
            throw new IllegalArgumentException(
                    "PDF vide ou supérieur à 10 Mo.");
        }

        if (filename == null
                || !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Nom de fichier PDF invalide.");
        }

        String mediaId = uploadPdf(medicalPhoneNumberId, pdf, filename);

        Map<String, Object> document = Map.of(
                "id", mediaId,
                "filename", filename,
                "caption", "Votre document médical."
        );

        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", recipient,
                "type", "document",
                "document", document
        );

        return restClient.post()
                .uri("/{version}/{phoneNumberId}/messages",
                        apiVersion, medicalPhoneNumberId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(WhatsAppMessageResponse.class);
    }

    private String uploadPdf(
            String medicalPhoneNumberId,
            byte[] pdf,
            String filename) {

        ByteArrayResource resource = new ByteArrayResource(pdf) {
            @Override
            public String getFilename() {
                return filename;
            }
        };

        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_PDF);

        HttpEntity<ByteArrayResource> fileEntity =
                new HttpEntity<>(resource, fileHeaders);

        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("messaging_product", "whatsapp");
        form.add("file", fileEntity);
        form.add("type", "application/pdf");

        JsonNode response = restClient.post()
                .uri("/{version}/{phoneNumberId}/media",
                        apiVersion, medicalPhoneNumberId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(form)
                .retrieve()
                .body(JsonNode.class);

        if (response == null || response.get("id") == null) {
            throw new IllegalStateException(
                    "Meta n'a pas retourné l'identifiant du PDF.");
        }

        return response.get("id").asText();
    }

    private void checkConfiguration() {

        if (accessToken.isBlank() || phoneNumberId.isBlank()) {
            throw new IllegalStateException(
                    "WhatsApp access token and phone number ID must be configured.");
        }
    }
}
