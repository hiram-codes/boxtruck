package com.example.boxtruck;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    // Spring writes this query by reading the method's name:
    // is there a quote with this status and pickup date, other than this id?
    boolean existsByStatusAndPickupDateAndIdNot(QuoteStatus status, LocalDate pickupDate, Long id);
}
