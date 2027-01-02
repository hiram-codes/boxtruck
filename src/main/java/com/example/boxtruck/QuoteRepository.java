package com.example.boxtruck;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    // Spring writes this query by reading the method's name:
    // is there a quote, other than this id, holding this slot?
    boolean existsByBookedSlotAndIdNot(String bookedSlot, Long id);
}
