
package com.piolet.piolet_whats.medical.prescription;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/medical/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> uploadPrescription(
            @RequestParam Long patientId,
            @RequestParam String analysisReference,
            @RequestParam("file") MultipartFile file) {

        try {
            Prescription prescription = prescriptionService.uploadPrescription(
                    patientId,
                    analysisReference,
                    file
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(prescription);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("Erreur pendant le stockage du PDF.");
        }
    }

    @PostMapping("/{id}/authorize")
    public ResponseEntity<?> authorizePrescription(
            @PathVariable Long id,
            @RequestParam String authorizedBy) {

        try {
            Prescription prescription =
                    prescriptionService.authorizePrescription(id, authorizedBy);

            return ResponseEntity.ok(prescription);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<Prescription> getAllPrescriptions() {
        return prescriptionService.getAllPrescriptions();
    }
}
