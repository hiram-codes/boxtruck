package com.example.boxtruck;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

// Business rules live in a service, so the controller only handles web requests.
// The rule here: one truck, so one job each morning and afternoon.
@Service
public class BookingService {

    private final QuoteRepository quoteRepository;

    public BookingService(QuoteRepository quoteRepository) {
        this.quoteRepository = quoteRepository;
    }

    public Quote changeStatus(Quote quote, QuoteStatus newStatus) {
        // Check first, so the usual case gets a clear message.
        if (newStatus == QuoteStatus.BOOKED && truckIsTaken(quote)) {
            throw conflict(quote);
        }

        quote.setStatus(newStatus);
        try {
            return quoteRepository.saveAndFlush(quote);
        } catch (DataIntegrityViolationException e) {
            // Two people could pass the check above at the same moment. The
            // database's unique rule on booked_slot still stops the second one.
            throw conflict(quote);
        }
    }

    private boolean truckIsTaken(Quote quote) {
        return quoteRepository.existsByBookedSlotAndIdNot(slot(quote), quote.getId());
    }

    private String slot(Quote quote) {
        return quote.getPickupDate() + " " + quote.getTimeWindow();
    }

    private BookingConflictException conflict(Quote quote) {
        return new BookingConflictException(
                "The truck is already booked on " + quote.getPickupDate() + " in the "
                        + quote.getTimeWindow().name().toLowerCase() + ".");
    }
}
