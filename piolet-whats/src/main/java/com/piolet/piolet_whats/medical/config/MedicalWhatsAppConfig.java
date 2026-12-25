
package com.piolet.piolet_whats.medical.config;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_whatsapp_config")
public class MedicalWhatsAppConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "professional_phone", nullable = false, length = 20)
    private String professionalPhone;

    @Column(name = "phone_number_id", nullable = false, length = 100)
    private String phoneNumberId;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public MedicalWhatsAppConfig() {
    }

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getProfessionalPhone() {
        return professionalPhone;
    }

    public void setProfessionalPhone(String professionalPhone) {
        this.professionalPhone = professionalPhone;
    }

    public String getPhoneNumberId() {
        return phoneNumberId;
    }

    public void setPhoneNumberId(String phoneNumberId) {
        this.phoneNumberId = phoneNumberId;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
