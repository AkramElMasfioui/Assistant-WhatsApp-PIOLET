
package com.piolet.piolet_whats.medical.service;

import com.piolet.piolet_whats.medical.patient.Patient;
import com.piolet.piolet_whats.medical.patient.PatientService;
import com.piolet.piolet_whats.medical.patient.PhoneNumberNormalizer;
import com.piolet.piolet_whats.medical.prescription.Prescription;
import com.piolet.piolet_whats.medical.prescription.PrescriptionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class MedicalDocumentVerificationService {

    private final PatientService patientService;
    private final PrescriptionService prescriptionService;
    private final PhoneNumberNormalizer phoneNumberNormalizer;

    public MedicalDocumentVerificationService(
            PatientService patientService,
            PrescriptionService prescriptionService,
            PhoneNumberNormalizer phoneNumberNormalizer) {

        this.patientService = patientService;
        this.prescriptionService = prescriptionService;
        this.phoneNumberNormalizer = phoneNumberNormalizer;
    }

    @Transactional(readOnly = true)
    public VerificationResult verify(
            String whatsappSender,
            MedicalPdfParser.ExtractedMedicalData extractedData) {

        if (extractedData == null
                || extractedData.patientName() == null
                || extractedData.analysisReference() == null) {
            return VerificationResult.failure("PDF_INVALID");
        }

        // 1. Identifier le patient uniquement avec le numéro WhatsApp
        String phoneNumber;

        try {
            phoneNumber = phoneNumberNormalizer
                    .normalizeWhatsAppNumber(whatsappSender);
        } catch (IllegalArgumentException e) {
            return VerificationResult.failure("INVALID_SENDER");
        }

        Patient patient = patientService
                .findByPhoneNumber(phoneNumber)
                .orElse(null);

        if (patient == null) {
            return VerificationResult.failure("UNKNOWN_PATIENT");
        }

        // 2. Comparer le nom extrait avec le nom enregistré
        String pdfName = normalizeName(extractedData.patientName());
        String registeredName = normalizeName(patient.getFullName());

        if (!pdfName.equals(registeredName)) {
            return VerificationResult.failure("NAME_MISMATCH");
        }

        // 3. Rechercher les ordonnances autorisées
        String reference = extractedData.analysisReference()
                .trim()
                .toUpperCase(Locale.ROOT);

        List<Prescription> prescriptions =
                prescriptionService.findAuthorizedPrescriptions(
                        patient.getId(),
                        reference
                );

        // 4. Vérifier qu'il existe exactement une ordonnance
        if (prescriptions.isEmpty()) {
            return VerificationResult.failure("NO_AUTHORIZED_PRESCRIPTION");
        }

        if (prescriptions.size() > 1) {
            return VerificationResult.failure("MULTIPLE_PRESCRIPTIONS");
        }

        return VerificationResult.success(prescriptions.get(0));
    }

    private String normalizeName(String name) {

        return Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    public record VerificationResult(
            boolean valid,
            String reason,
            Prescription prescription) {

        public static VerificationResult success(Prescription prescription) {
            return new VerificationResult(true, "OK", prescription);
        }

        public static VerificationResult failure(String reason) {
            return new VerificationResult(false, reason, null);
        }
    }
}
