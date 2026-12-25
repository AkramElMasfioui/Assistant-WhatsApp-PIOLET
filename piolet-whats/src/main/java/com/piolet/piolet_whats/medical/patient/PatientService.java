
package com.piolet.piolet_whats.medical.patient;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional
    public Patient createPatient(String fullName, String phoneNumber) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du patient est obligatoire."
            );
        }

        if (phoneNumber == null || !phoneNumber.matches("^\\+[1-9]\\d{7,14}$")) {
            throw new IllegalArgumentException(
                    "Le numéro doit être au format international, par exemple +212600000000."
            );
        }

        if (patientRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException(
                    "Ce numéro de téléphone existe déjà."
            );
        }

        Patient patient = new Patient();
        patient.setFullName(fullName.trim());
        patient.setPhoneNumber(phoneNumber);

        return patientRepository.save(patient);
    }

    @Transactional(readOnly = true)
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Patient> findByPhoneNumber(String phoneNumber) {
        return patientRepository.findByPhoneNumber(phoneNumber);
    }
}
