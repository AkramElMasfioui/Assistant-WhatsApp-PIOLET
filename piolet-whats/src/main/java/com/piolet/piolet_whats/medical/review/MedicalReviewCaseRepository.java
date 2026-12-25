
package com.piolet.piolet_whats.medical.review;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicalReviewCaseRepository
        extends JpaRepository<MedicalReviewCase, Long> {

    List<MedicalReviewCase> findAllByOrderByCreatedAtDesc();

    boolean existsByWhatsappMessageId(String whatsappMessageId);
}
