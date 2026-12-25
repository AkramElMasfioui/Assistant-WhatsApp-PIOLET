
package com.piolet.piolet_whats.medical.prescription;

import com.piolet.piolet_whats.medical.patient.Patient;
import com.piolet.piolet_whats.medical.patient.PatientRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PrescriptionService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final Path storageDirectory;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            PatientRepository patientRepository,
            @Value("${medical.storage.directory:${user.home}/piolet-medical-files}")
            String storageDirectory) {

        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
        this.storageDirectory = Path.of(storageDirectory).toAbsolutePath().normalize();
    }

    @Transactional
    public Prescription uploadPrescription(
            Long patientId,
            String analysisReference,
            MultipartFile file) throws IOException {

        if (patientId == null) {
            throw new IllegalArgumentException("Le patient est obligatoire.");
        }

        if (analysisReference == null || analysisReference.isBlank()) {
            throw new IllegalArgumentException("La référence d'analyse est obligatoire.");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier PDF est obligatoire.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Le fichier dépasse la limite de 10 Mo.");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null ||
                !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Seuls les fichiers PDF sont acceptés.");
        }

        String contentType = file.getContentType();

        if (!"application/pdf".equalsIgnoreCase(contentType)) {
            throw new IllegalArgumentException("Le type du fichier doit être application/pdf.");
        }

        byte[] signature = file.getInputStream().readNBytes(5);

        if (!"%PDF-".equals(new String(signature))) {
            throw new IllegalArgumentException("Le contenu du fichier n'est pas un PDF valide.");
        }

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient introuvable."));

        Files.createDirectories(storageDirectory);

        String storedFilename = UUID.randomUUID() + ".pdf";
        Path destination = storageDirectory.resolve(storedFilename).normalize();

        if (!destination.startsWith(storageDirectory)) {
            throw new IllegalArgumentException("Nom de fichier invalide.");
        }

        file.transferTo(destination);

        try {
            Prescription prescription = new Prescription();
            prescription.setPatient(patient);
            prescription.setAnalysisReference(analysisReference.trim());
            prescription.setStoredFilename(storedFilename);
            prescription.setOriginalFilename(
                    Path.of(originalFilename).getFileName().toString()
            );
            prescription.setContentType("application/pdf");
            prescription.setSizeBytes(file.getSize());
            prescription.setAuthorized(false);

            return prescriptionRepository.save(prescription);

        } catch (RuntimeException e) {
            Files.deleteIfExists(destination);
            throw e;
        }
    }

    @Transactional
    public Prescription authorizePrescription(Long prescriptionId, String authorizedBy) {

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ordonnance introuvable."));

        if (prescription.isAuthorized()) {
            throw new IllegalArgumentException("Cette ordonnance est déjà autorisée.");
        }

        if (authorizedBy == null || authorizedBy.isBlank()) {
            throw new IllegalArgumentException("Le médecin autorisateur est obligatoire.");
        }

        prescription.setAuthorized(true);
        prescription.setAuthorizedAt(LocalDateTime.now());
        prescription.setAuthorizedBy(authorizedBy.trim());

        return prescriptionRepository.save(prescription);
    }

    @Transactional(readOnly = true)
    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepository.findAll();
    }
    @Transactional(readOnly = true)
    public Path getAuthorizedPrescriptionFile(Long prescriptionId) throws IOException {

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ordonnance introuvable."));

        if (!prescription.isAuthorized()) {
            throw new IllegalArgumentException(
                    "Cette ordonnance n'a pas été autorisée par le médecin."
            );
        }

        Path file = storageDirectory.resolve(prescription.getStoredFilename())
                .normalize();

        if (!file.startsWith(storageDirectory) || !Files.isRegularFile(file)) {
            throw new IOException("Fichier PDF introuvable.");
        }

        return file;
    }

    @Transactional(readOnly = true)
    public Prescription getPrescription(Long prescriptionId) {

        return prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ordonnance introuvable."));
    }
    @Transactional(readOnly = true)
    public List<Prescription> findAuthorizedPrescriptions(
            Long patientId,
            String analysisReference) {

        if (patientId == null || analysisReference == null
                || analysisReference.isBlank()) {
            return List.of();
        }

        return prescriptionRepository
                .findByPatientIdAndAnalysisReferenceAndAuthorizedTrue(
                        patientId,
                        analysisReference.trim()
                );
    }@Transactional
    public boolean claimPrescriptionForSending(Long prescriptionId) {
        return prescriptionRepository.claimPrescriptionForSending(prescriptionId) == 1;
    }

    @Transactional
    public boolean updateSendingStatus(Long prescriptionId, String status) {

        if (!List.of("ENVOYEE", "A_VERIFIER", "PRETE").contains(status)) {
            throw new IllegalArgumentException("Statut invalide.");
        }

        return prescriptionRepository.updateSendingStatus(
                prescriptionId,
                status
        ) == 1;
    }
}
