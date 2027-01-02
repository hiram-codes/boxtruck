package com.example.boxtruck;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class AttemptLimiterTests {

    // A clock the test can move forward, so it doesn't have to wait 10 minutes.
    private static class FakeClock extends Clock {
        private Instant now = Instant.parse("2027-01-01T00:00:00Z");

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private final FakeClock clock = new FakeClock();
    private final AttemptLimiter limiter = new AttemptLimiter(2, Duration.ofMinutes(10), clock);

    @Test
    void stopsAVisitorAfterTheLimitButNotOthers() {
        assertTrue(limiter.tryAttempt("a"));
        assertTrue(limiter.tryAttempt("a"));
        assertTrue(limiter.isBlocked("a"));
        assertFalse(limiter.tryAttempt("a"));
        assertTrue(limiter.tryAttempt("b"));
    }

    @Test
    void letsTheVisitorBackInLater() {
        limiter.tryAttempt("a");
        limiter.tryAttempt("a");
        clock.now = clock.now.plus(Duration.ofMinutes(10));
        assertFalse(limiter.isBlocked("a"));
        assertTrue(limiter.tryAttempt("a"));
    }
}
