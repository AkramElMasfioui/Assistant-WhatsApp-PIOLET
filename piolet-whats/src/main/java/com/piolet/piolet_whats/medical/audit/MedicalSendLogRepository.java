
package com.piolet.piolet_whats.medical.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalSendLogRepository
        extends JpaRepository<MedicalSendLog, Long> {

    List<MedicalSendLog> findAllByOrderBySentAtDesc();

    List<MedicalSendLog> findByRecipientPhoneOrderBySentAtDesc(
            String recipientPhone
    );

    boolean existsByPrescriptionId(Long prescriptionId);
}
