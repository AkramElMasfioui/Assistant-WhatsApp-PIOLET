package com.piolet.piolet_whats.whatsapp.controller;

import com.piolet.piolet_whats.whatsapp.service.WebhookService;
import com.piolet.piolet_whats.whatsapp.service.WebhookSignatureService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/webhook/whatsapp")
public class WebhookController {

    private final WebhookService webhookService;
    private final WebhookSignatureService signatureService;
    private final ObjectMapper objectMapper;
    private final String verifyToken;

    public WebhookController(
            WebhookService webhookService,
            WebhookSignatureService signatureService,
            ObjectMapper objectMapper,
            @Value("${whatsapp.webhook.verify-token:}") String verifyToken) {
        this.webhookService = webhookService;
        this.signatureService = signatureService;
        this.objectMapper = objectMapper;
        this.verifyToken = verifyToken;
    }

    @GetMapping
    public ResponseEntity<String> verify(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {
        if ("subscribe".equals(mode) && token != null && challenge != null && !verifyToken.isBlank()
                && MessageDigest.isEqual(
                        verifyToken.getBytes(StandardCharsets.UTF_8),
                        token.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping
    public ResponseEntity<Void> receive(
            @RequestBody byte[] rawBody,
            @RequestHeader(name = "X-Hub-Signature-256", required = false) String signature) {
        if (!signatureService.isValid(rawBody, signature)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            JsonNode payload = objectMapper.readTree(rawBody);
            System.out.println("WEBHOOK PAYLOAD : " + payload);
            webhookService.process(payload);
            return ResponseEntity.ok().build();
        } catch (JacksonException exception) {
            return ResponseEntity.badRequest().build();
        }
    }
}
