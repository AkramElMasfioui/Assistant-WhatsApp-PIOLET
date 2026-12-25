
package com.piolet.piolet_whats.medical.send;

import com.piolet.piolet_whats.whatsapp.dto.WhatsAppMessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/medical/prescriptions")
public class MedicalPrescriptionSendController {

    private final MedicalPrescriptionSendService sendService;

    public MedicalPrescriptionSendController(
            MedicalPrescriptionSendService sendService) {
        this.sendService = sendService;
    }

    @PostMapping("/{id}/send")
    public ResponseEntity<?> sendPrescription(@PathVariable Long id) {
        try {
            WhatsAppMessageResponse response =
                    sendService.sendPrescription(id);

            return ResponseEntity.ok(Map.of(
                    "message", "Ordonnance envoyée à WhatsApp.",
                    "whatsappResponse", response
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));

        } catch (IOException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
