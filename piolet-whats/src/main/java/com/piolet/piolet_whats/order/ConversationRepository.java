
package com.piolet.piolet_whats.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByCustomerPhone(String customerPhone);

    @Modifying
    @Query(value = """
        INSERT INTO conversations (
            customer_phone, created_at, updated_at
        )
        VALUES (
            :phone, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
        )
        ON CONFLICT (customer_phone) DO NOTHING
        """, nativeQuery = true)
    int createIfNotExists(@Param("phone") String phone);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Conversation c WHERE c.customerPhone = :phone")
    Optional<Conversation> findByPhoneForUpdate(
            @Param("phone") String phone
    );
}
