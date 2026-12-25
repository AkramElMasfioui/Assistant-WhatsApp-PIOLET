package com.piolet.piolet_whats.medical.review;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicalReviewCaseService {

    private final MedicalReviewCaseRepository repository;

    public MedicalReviewCaseService(MedicalReviewCaseRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void createIfAbsent(
            String whatsappMessageId,
            String senderPhone,
            String reasonCode
    ) {
        if (whatsappMessageId == null || whatsappMessageId.isBlank()
                || senderPhone == null || senderPhone.isBlank()
                || reasonCode == null || reasonCode.isBlank()) {
            throw new IllegalArgumentException("Informations de vérification invalides.");
        }

        if (repository.existsByWhatsappMessageId(whatsappMessageId)) {
            return;
        }

        MedicalReviewCase reviewCase = new MedicalReviewCase();
        reviewCase.setWhatsappMessageId(whatsappMessageId);
        reviewCase.setSenderPhone(senderPhone);
        reviewCase.setReasonCode(reasonCode);
        reviewCase.setStatus("A_TRAITER");

        repository.save(reviewCase);
    }

    @Transactional(readOnly = true)
    public List<MedicalReviewCase> getAllCases() {
        return repository.findAllByOrderByCreatedAtDesc();
    }
}