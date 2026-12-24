
package com.piolet.piolet_whats.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

import java.util.List;
import java.util.Optional;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    List<Quote> findByConversation_IdOrderByQuoteNumberAsc(Long conversationId);

    Optional<Quote> findFirstByConversation_IdOrderByQuoteNumberDesc(
            Long conversationId
    );

    Optional<Quote> findByConversation_IdAndQuoteNumber(
            Long conversationId,
            Integer quoteNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM Quote q WHERE q.id = :id")
    Optional<Quote> findByIdForUpdate(@Param("id") Long id);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT q FROM Quote q
        WHERE q.conversation.id = :conversationId
        AND q.quoteNumber = :quoteNumber
    """)

    Optional<Quote> findByConversationAndNumberForUpdate(
            @Param("conversationId") Long conversationId,
            @Param("quoteNumber") Integer quoteNumber
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT q FROM Quote q
    WHERE q.conversation.id = :conversationId
    AND q.status = :status
""")
    Optional<Quote> findActiveQuoteForUpdate(
            @Param("conversationId") Long conversationId,
            @Param("status") QuoteStatus status
    );

}
