
package com.piolet.piolet_whats.medical.audit;

import com.piolet.piolet_whats.medical.prescription.Prescription;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicalSendLogService {

    private final MedicalSendLogRepository repository;

    public MedicalSendLogService(MedicalSendLogRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MedicalSendLog> getAllLogs() {
        return repository.findAllByOrderBySentAtDesc();
    }

    @Transactional(readOnly = true)
    public List<MedicalSendLog> getLogsByRecipient(String phoneNumber) {
        return repository.findByRecipientPhoneOrderBySentAtDesc(phoneNumber);
    }

    @Transactional
    public MedicalSendLog createLog(
            Prescription prescription,
            String recipientPhone,
            String status
    ) {
        MedicalSendLog log = new MedicalSendLog();
        log.setPrescription(prescription);
        log.setRecipientPhone(recipientPhone);
        log.setStatus(status);

        return repository.save(log);
    }

    @Transactional
    public void updateLog(
            Long logId,
            String status,
            String messageId,
            String errorMessage
    ) {
        MedicalSendLog log = repository.findById(logId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Journal introuvable."));

        log.setStatus(status);
        log.setWhatsappMessageId(messageId);
        log.setErrorMessage(errorMessage);
    }

    @Transactional(readOnly = true)
    public boolean alreadySent(Long prescriptionId) {
        return repository.existsByPrescriptionId(prescriptionId);
    }
}
