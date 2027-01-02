package com.example.boxtruck;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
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

    public QuoteController(QuoteRepository quoteRepository) {
        this.quoteRepository = quoteRepository;
    }

    // Anyone can send a quote request. 201 means "created".
    @PostMapping("/quotes")
    @ResponseStatus(HttpStatus.CREATED)
    public Quote createQuote(@Valid @RequestBody Quote quote) {
        return quoteRepository.save(quote);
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
        Quote quote = getQuote(id);
        quote.setStatus(update.status());
        return quoteRepository.save(quote);
    }
}
