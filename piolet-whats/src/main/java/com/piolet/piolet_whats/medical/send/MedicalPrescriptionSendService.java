
package com.piolet.piolet_whats.medical.send;

import com.piolet.piolet_whats.medical.audit.MedicalSendLogService;
import com.piolet.piolet_whats.medical.config.MedicalWhatsAppConfig;
import com.piolet.piolet_whats.medical.config.MedicalWhatsAppConfigService;
import com.piolet.piolet_whats.medical.prescription.Prescription;
import com.piolet.piolet_whats.medical.prescription.PrescriptionService;
import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageResponse;
import com.piolet.piolet_whats.whatsapp.service.WhatsAppClient;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class MedicalPrescriptionSendService {

    private final PrescriptionService prescriptionService;
    private final MedicalWhatsAppConfigService configService;
    private final MedicalSendLogService logService;
    private final WhatsAppClient whatsAppClient;

    public MedicalPrescriptionSendService(
            PrescriptionService prescriptionService,
            MedicalWhatsAppConfigService configService,
            MedicalSendLogService logService,
            WhatsAppClient whatsAppClient) {

        this.prescriptionService = prescriptionService;
        this.configService = configService;
        this.logService = logService;
        this.whatsAppClient = whatsAppClient;
    }

    public WhatsAppMessageResponse sendPrescription(Long prescriptionId)
            throws IOException {

        Prescription prescription =
                prescriptionService.getPrescription(prescriptionId);

        if (!prescription.isAuthorized()) {
            throw new IllegalArgumentException(
                    "Le médecin doit autoriser l'ordonnance avant l'envoi.");
        }

        if (logService.alreadySent(prescriptionId)) {
            throw new IllegalArgumentException(
                    "Cette ordonnance est déjà envoyée ou en cours d'envoi.");
        }

        MedicalWhatsAppConfig config = configService.getConfig();

        if (config == null) {
            throw new IllegalStateException(
                    "La configuration WhatsApp du médecin est absente.");
        }

        String recipient = prescription.getPatient().getPhoneNumber();

        Path pdfPath =
                prescriptionService.getAuthorizedPrescriptionFile(prescriptionId);

        byte[] pdf = Files.readAllBytes(pdfPath);

        var log = logService.createLog(
                prescription,
                recipient,
                "SENDING"
        );

        try {
            WhatsAppMessageResponse response =
                    whatsAppClient.sendPdfDocument(
                            recipient,
                            config.getPhoneNumberId(),
                            pdf,
                            prescription.getStoredFilename()
                    );

            String messageId = null;

            if (response != null
                    && response.messages() != null
                    && !response.messages().isEmpty()) {
                messageId = response.messages().get(0).id();
            }

            if (messageId == null || messageId.isBlank()) {
                logService.updateLog(
                        log.getId(),
                        "UNKNOWN",
                        null,
                        "Réponse Meta sans identifiant de message."
                );

                throw new IllegalStateException(
                        "Meta n'a pas confirmé l'identifiant du message.");
            }

            logService.updateLog(
                    log.getId(),
                    "SENT",
                    messageId,
                    null
            );

            return response;

        } catch (RuntimeException e) {

            logService.updateLog(
                    log.getId(),
                    "UNKNOWN",
                    null,
                    "Résultat incertain : " + e.getMessage()
            );

            throw e;
        }
    }
}
