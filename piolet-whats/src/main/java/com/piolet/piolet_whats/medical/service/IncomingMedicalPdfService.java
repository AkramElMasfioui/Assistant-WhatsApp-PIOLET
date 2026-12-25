
package com.piolet.piolet_whats.medical.service;
import com.piolet.piolet_whats.medical.audit.MedicalSendLogService;
import com.piolet.piolet_whats.medical.config.MedicalWhatsAppConfig;
import com.piolet.piolet_whats.medical.config.MedicalWhatsAppConfigService;
import com.piolet.piolet_whats.medical.patient.PhoneNumberNormalizer;
import com.piolet.piolet_whats.medical.prescription.Prescription;
import com.piolet.piolet_whats.medical.prescription.PrescriptionService;
import com.piolet.piolet_whats.medical.review.MedicalReviewCaseService;
import com.piolet.piolet_whats.whatsapp.service.PdfTextExtractor;
import com.piolet.piolet_whats.whatsapp.service.WhatsAppClient;

import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class IncomingMedicalPdfService {

    private static final String REVIEW_MESSAGE =
            "Votre document n'a pas pu être traité automatiquement. "
                    + "Notre équipe va vérifier votre demande.";

    private final WhatsAppClient whatsAppClient;
    private final PdfTextExtractor pdfTextExtractor;
    private final MedicalPdfParser medicalPdfParser;
    private final MedicalDocumentVerificationService verificationService;
    private final MedicalReviewCaseService reviewCaseService;
    private final MedicalWhatsAppConfigService configService;
    private final PrescriptionService prescriptionService;
    private final PhoneNumberNormalizer phoneNumberNormalizer;
    private final MedicalSendLogService medicalSendLogService;

    public IncomingMedicalPdfService(
            WhatsAppClient whatsAppClient,
            PdfTextExtractor pdfTextExtractor,
            MedicalPdfParser medicalPdfParser,
            MedicalDocumentVerificationService verificationService,
            MedicalReviewCaseService reviewCaseService,
            MedicalWhatsAppConfigService configService,
            PrescriptionService prescriptionService,
            PhoneNumberNormalizer phoneNumberNormalizer,
            MedicalSendLogService medicalSendLogService
    ) {
        this.whatsAppClient = whatsAppClient;
        this.pdfTextExtractor = pdfTextExtractor;
        this.medicalPdfParser = medicalPdfParser;
        this.verificationService = verificationService;
        this.reviewCaseService = reviewCaseService;
        this.configService = configService;
        this.prescriptionService = prescriptionService;
        this.phoneNumberNormalizer = phoneNumberNormalizer;
        this.medicalSendLogService = medicalSendLogService;
    }

    public String process(
            String whatsappMessageId,
            String sender,
            String mediaId
    ) {
        String recipient;

        try {
            recipient = phoneNumberNormalizer.normalizeWhatsAppNumber(sender);
        } catch (Exception exception) {
            createReviewCase(whatsappMessageId, sender, "INVALID_SENDER");
            return REVIEW_MESSAGE;
        }

        try {
            if (mediaId == null || mediaId.isBlank()) {
                createReviewCase(whatsappMessageId, recipient, "MISSING_MEDIA_ID");
                return REVIEW_MESSAGE;
            }

            MedicalWhatsAppConfig config = configService.getConfig();

            if (config == null || config.getPhoneNumberId() == null
                    || config.getPhoneNumberId().isBlank()) {
                createReviewCase(whatsappMessageId, recipient, "MISSING_CONFIG");
                return REVIEW_MESSAGE;
            }

            byte[] incomingPdf = whatsAppClient.downloadPdf(mediaId);
            String extractedText = pdfTextExtractor.extractText(incomingPdf);

            MedicalPdfParser.ExtractedMedicalData data =
                    medicalPdfParser.parse(extractedText);

            var verification = verificationService.verify(sender, data);

            if (!verification.valid()) {
                createReviewCase(
                        whatsappMessageId,
                        recipient,
                        verification.reason()
                );
                return REVIEW_MESSAGE;
            }

            Prescription prescription = verification.prescription();

            Path prescriptionPath =
                    prescriptionService.getAuthorizedPrescriptionFile(
                            prescription.getId()
                    );

            byte[] authorizedPdf = Files.readAllBytes(prescriptionPath);

            if (!prescriptionService.claimPrescriptionForSending(
                    prescription.getId())) {
                createReviewCase(
                        whatsappMessageId,
                        recipient,
                        "PRESCRIPTION_ALREADY_CLAIMED"
                );
                return REVIEW_MESSAGE;
            }

            try {
                var response = whatsAppClient.sendPdfDocument(
                        recipient,
                        config.getPhoneNumberId(),
                        authorizedPdf,
                        prescription.getStoredFilename()
                );

                if (response == null
                        || response.messages() == null
                        || response.messages().isEmpty()
                        || response.messages().get(0).id() == null
                        || response.messages().get(0).id().isBlank()) {

                    prescriptionService.updateSendingStatus(
                            prescription.getId(),
                            "A_VERIFIER"
                    );

                    createReviewCase(
                            whatsappMessageId,
                            recipient,
                            "SEND_RESULT_UNCERTAIN"
                    );

                    return REVIEW_MESSAGE;
                }

                String whatsappMessageIdSent =
                        response.messages().get(0).id();

                prescriptionService.updateSendingStatus(
                        prescription.getId(),
                        "ENVOYEE"
                );

                medicalSendLogService.createLog(
                        prescription,
                        recipient,
                        "SENT"
                );

                return "Votre document a été vérifié. "
                        + "L'ordonnance autorisée vous a été envoyée.";

            } catch (Exception exception) {

                prescriptionService.updateSendingStatus(
                        prescription.getId(),
                        "A_VERIFIER"
                );

                createReviewCase(
                        whatsappMessageId,
                        recipient,
                        "SEND_RESULT_UNCERTAIN"
                );

                return REVIEW_MESSAGE;
            }

        } catch (Exception exception) {
            createReviewCase(
                    whatsappMessageId,
                    recipient,
                    "DOCUMENT_PROCESSING_ERROR"
            );

            return REVIEW_MESSAGE;
        }
    }

    private void createReviewCase(
            String messageId,
            String sender,
            String reason
    ) {
        try {
            reviewCaseService.createIfAbsent(messageId, sender, reason);
        } catch (Exception ignored) {
            // Ne jamais enregistrer le contenu médical dans les logs.
        }
    }
}
