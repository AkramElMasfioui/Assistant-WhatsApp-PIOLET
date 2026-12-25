
package com.piolet.piolet_whats.medical.patient;

import org.springframework.stereotype.Component;

@Component
public class PhoneNumberNormalizer {

    public String normalizeWhatsAppNumber(String phoneNumber) {

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Numéro WhatsApp absent.");
        }

        String normalized = phoneNumber.trim();

        // Supprimer les espaces et les caractères de séparation
        normalized = normalized.replaceAll("[\\s()-]", "");

        // Ajouter + si Meta transmet le numéro sans le préfixe
        if (!normalized.startsWith("+")) {
            normalized = "+" + normalized;
        }

        if (!normalized.matches("^\\+[1-9]\\d{7,14}$")) {
            throw new IllegalArgumentException("Numéro WhatsApp invalide.");
        }

        return normalized;
    }
}
