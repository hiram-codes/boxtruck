package com.example.boxtruck;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuoteController {

    @PostMapping("/quotes")
    public Quote createQuote(@Valid @RequestBody Quote quote) {
        return quote;
    }
}