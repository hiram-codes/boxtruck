package com.example.boxtruck;

import jakarta.validation.constraints.NotNull;

// The JSON the admin page sends to change a status: {"status": "BOOKED"}
public record StatusUpdate(@NotNull(message = "Please choose a status") QuoteStatus status) {
}
