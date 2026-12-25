
package com.piolet.piolet_whats.medical.config;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medical/config")
public class MedicalWhatsAppConfigController {

    private final MedicalWhatsAppConfigService service;

    public MedicalWhatsAppConfigController(
            MedicalWhatsAppConfigService service) {
        this.service = service;
    }

    @GetMapping
    public MedicalWhatsAppConfig getConfig() {
        return service.getConfig();
    }

    @PutMapping
    public MedicalWhatsAppConfig saveConfig(
            @RequestBody ConfigRequest request) {

        return service.saveConfig(
                request.professionalPhone(),
                request.phoneNumberId()
        );
    }

    public record ConfigRequest(
            String professionalPhone,
            String phoneNumberId
    ) {
    }
}
