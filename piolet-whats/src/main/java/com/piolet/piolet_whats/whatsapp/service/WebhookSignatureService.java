
package com.piolet.piolet_whats.whatsapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class WebhookSignatureService {

    private static final String HMAC_SHA256 = "HmacSHA256";

    private final String appSecret;

    public WebhookSignatureService(
            @Value("${whatsapp.app-secret:}") String appSecret) {
        this.appSecret = appSecret;
    }

    public boolean isValid(byte[] requestBody, String signatureHeader) {

        if (appSecret.isBlank()
                || signatureHeader == null
                || !signatureHeader.startsWith("sha256=")) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);

            mac.init(new SecretKeySpec(
                    appSecret.getBytes(StandardCharsets.UTF_8),
                    HMAC_SHA256
            ));

            byte[] expected = mac.doFinal(requestBody);

            byte[] supplied = HexFormat.of().parseHex(
                    signatureHeader.substring("sha256=".length())
            );

            return MessageDigest.isEqual(expected, supplied);

        } catch (IllegalArgumentException exception) {
            return false;

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to verify WhatsApp webhook signature",
                    exception
            );
        }
    }
}
