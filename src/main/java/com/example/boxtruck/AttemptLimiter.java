package com.example.boxtruck;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Counts attempts per visitor, so one person can't flood the site.
// Counts live in memory, so they start over when the server restarts.
public class AttemptLimiter {

    private record Attempts(int count, Instant resetsAt) {
    }

    private static final int CLEANUP_SIZE = 10_000;

    private final int max;
    private final Duration window;
    private final Clock clock;
    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

    public AttemptLimiter(int max, Duration window, Clock clock) {
        this.max = max;
        this.window = window;
        this.clock = clock;
    }

    // Counts one attempt. Returns false if the visitor is over the limit.
    public boolean tryAttempt(String visitor) {
        Instant now = clock.instant();
        if (attempts.size() > CLEANUP_SIZE) {
            attempts.values().removeIf(a -> !now.isBefore(a.resetsAt()));
        }
        // compute() is safe when several requests arrive at the same moment.
        Attempts updated = attempts.compute(visitor, (key, old) ->
                old == null || !now.isBefore(old.resetsAt())
                        ? new Attempts(1, now.plus(window))
                        : new Attempts(old.count() + 1, old.resetsAt()));
        return updated.count() <= max;
    }

    public boolean isBlocked(String visitor) {
        Attempts current = attempts.get(visitor);
        return current != null && clock.instant().isBefore(current.resetsAt()) && current.count() >= max;
    }
}
