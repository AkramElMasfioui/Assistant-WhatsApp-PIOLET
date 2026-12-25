
package com.piolet.piolet_whats.medical.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByPatientId(Long patientId);

    List<Prescription> findByAuthorized(boolean authorized);

    List<Prescription> findByPatientIdAndAnalysisReferenceAndAuthorizedTrue(
            Long patientId,
            String analysisReference
    );

    @Modifying
    @Query("""
        UPDATE Prescription p
        SET p.status = 'EN_COURS'
        WHERE p.id = :id
          AND p.authorized = true
          AND p.status = 'PRETE'
    """)
    int claimPrescriptionForSending(@Param("id") Long id);

    @Modifying
    @Query("""
        UPDATE Prescription p
        SET p.status = :status
        WHERE p.id = :id
          AND p.status = 'EN_COURS'
    """)
    int updateSendingStatus(
            @Param("id") Long id,
            @Param("status") String status
    );
}
