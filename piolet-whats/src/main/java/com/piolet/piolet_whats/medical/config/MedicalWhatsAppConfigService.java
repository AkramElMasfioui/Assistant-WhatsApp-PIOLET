
package com.piolet.piolet_whats.medical.config;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicalWhatsAppConfigService {

    private final MedicalWhatsAppConfigRepository repository;

    public MedicalWhatsAppConfigService(
            MedicalWhatsAppConfigRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MedicalWhatsAppConfig saveConfig(
            String professionalPhone,
            String phoneNumberId) {

        if (professionalPhone == null ||
                !professionalPhone.matches("^\\+[1-9]\\d{7,14}$")) {
            throw new IllegalArgumentException(
                    "Numéro professionnel invalide. Format attendu : +212..."
            );
        }

        if (phoneNumberId == null || phoneNumberId.isBlank()) {
            throw new IllegalArgumentException(
                    "Le phone_number_id est obligatoire."
            );
        }

        MedicalWhatsAppConfig config = repository
                .findFirstByOrderByIdAsc()
                .orElseGet(MedicalWhatsAppConfig::new);

        config.setProfessionalPhone(professionalPhone);
        config.setPhoneNumberId(phoneNumberId.trim());

        return repository.save(config);
    }

    @Transactional(readOnly = true)
    public MedicalWhatsAppConfig getConfig() {
        return repository.findFirstByOrderByIdAsc()
                .orElse(null);
    }
}
