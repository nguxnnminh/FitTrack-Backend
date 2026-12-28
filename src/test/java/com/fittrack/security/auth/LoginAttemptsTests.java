package com.fittrack.security.auth;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptsTests {
    @Test
    void rejectsSixthAttemptAndAllowsItWhenWindowExpires() {
        class TestClock extends Clock {
            private Instant now = Instant.EPOCH;

            @Override
            public Instant instant() { return now; }

            @Override
            public ZoneId getZone() { return ZoneOffset.UTC; }

            @Override
            public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        }
        TestClock clock = new TestClock();
        LoginAttempts attempts = new LoginAttempts(clock);
        LoginAttempts confirmations = new LoginAttempts(clock);
        for (int attempt = 0; attempt < 5; attempt++) {
            assertThat(attempts.reserve("user@example.test", "127.0.0.1")).isTrue();
            assertThat(confirmations.reserveAccount("user@example.test")).isTrue();
        }
        assertThat(attempts.reserve("user@example.test", "127.0.0.2")).isFalse();
        assertThat(confirmations.reserveAccount("user@example.test")).isFalse();
        clock.now = clock.now.plusSeconds(15 * 60);
        assertThat(attempts.reserve("user@example.test", "127.0.0.2")).isTrue();
        assertThat(confirmations.reserveAccount("user@example.test")).isTrue();
    }
}
