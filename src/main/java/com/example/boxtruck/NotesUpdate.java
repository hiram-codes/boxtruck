package com.example.boxtruck;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The JSON the admin page sends to save private notes: {"notes": "Call after 3pm"}
public record NotesUpdate(
        @NotNull @Size(max = 2000, message = "Notes can be up to 2,000 characters") String notes) {
}
