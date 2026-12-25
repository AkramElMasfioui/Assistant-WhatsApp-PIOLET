
package com.piolet.piolet_whats.medical.review;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_review_cases")
public class MedicalReviewCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "whatsapp_message_id", nullable = false, unique = true)
    private String whatsappMessageId;

    @Column(name = "sender_phone", nullable = false, length = 20)
    private String senderPhone;

    @Column(name = "reason_code", nullable = false, length = 50)
    private String reasonCode;

    @Column(nullable = false, length = 20)
    private String status = "A_TRAITER";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public MedicalReviewCase() {
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null || status.isBlank()) {
            status = "A_TRAITER";
        }
    }

    public Long getId() { return id; }

    public String getWhatsappMessageId() { return whatsappMessageId; }
    public void setWhatsappMessageId(String whatsappMessageId) {
        this.whatsappMessageId = whatsappMessageId;
    }

    public String getSenderPhone() { return senderPhone; }
    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getReasonCode() { return reasonCode; }
    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
