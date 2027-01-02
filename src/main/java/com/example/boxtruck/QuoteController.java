package com.example.boxtruck;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class QuoteController {

    private final QuoteRepository quoteRepository;
    private final BookingService bookingService;
    private final EmailService emailService;

    public QuoteController(QuoteRepository quoteRepository, BookingService bookingService,
            EmailService emailService) {
        this.quoteRepository = quoteRepository;
        this.bookingService = bookingService;
        this.emailService = emailService;
    }

    // Anyone can send a quote request. 201 means "created".
    @PostMapping("/quotes")
    @ResponseStatus(HttpStatus.CREATED)
    public Quote createQuote(@Valid @RequestBody Quote quote) {
        // A filled-in trap box means a bot. Answer normally, but save nothing.
        if (quote.getWebsite() != null && !quote.getWebsite().isBlank()) {
            return quote;
        }
        Quote saved = quoteRepository.save(quote);
        emailService.newQuote(saved);
        return saved;
    }

    // Admin only (see SecurityConfig). Newest quotes come first.
    @GetMapping("/quotes")
    public List<Quote> getQuotes() {
        return quoteRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // Admin only. Sends a 404 if there is no quote with that id.
    @GetMapping("/quotes/{id}")
    public Quote getQuote(@PathVariable Long id) {
        return quoteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // Admin only. PATCH means "change part of something that already exists".
    @PatchMapping("/quotes/{id}/status")
    public Quote updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdate update) {
        return bookingService.changeStatus(getQuote(id), update.status());
    }

    // Admin only. Saves private notes about a quote.
    @PatchMapping("/quotes/{id}/notes")
    public Quote updateNotes(@PathVariable Long id, @Valid @RequestBody NotesUpdate update) {
        Quote quote = getQuote(id);
        quote.setNotes(update.notes());
        return quoteRepository.save(quote);
    }

    // 409 means "this clashes with something that already exists".
    @ExceptionHandler(BookingConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleConflict(BookingConflictException ex) {
        return Map.of("message", ex.getMessage());
    }
}
