
package com.piolet.piolet_whats.medical.service;

import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MedicalPdfParser {

    private static final Pattern PATIENT_PATTERN = Pattern.compile(
            "Nom du patient\\s+(.+?)\\s+Référence d'analyse",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final Pattern REFERENCE_PATTERN = Pattern.compile(
            "Référence d'analyse\\s+([A-Z0-9-]+)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    public ExtractedMedicalData parse(String text) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("PDF vide.");
        }

        Matcher patientMatcher = PATIENT_PATTERN.matcher(text);
        Matcher referenceMatcher = REFERENCE_PATTERN.matcher(text);

        if (!patientMatcher.find() || !referenceMatcher.find()) {
            throw new IllegalArgumentException(
                    "Nom du patient ou référence introuvable."
            );
        }

        String patientName = patientMatcher.group(1).trim();
        String reference = referenceMatcher.group(1).trim();

        return new ExtractedMedicalData(patientName, reference);
    }

    public record ExtractedMedicalData(
            String patientName,
            String analysisReference
    ) {}
}
