
package com.piolet.piolet_whats.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    boolean existsByQuote_Id(Long quoteId);

    Optional<CustomerOrder> findByQuote_Id(Long quoteId);
}
