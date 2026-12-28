package com.fittrack.security.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public final class LoginAttempts {

    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int MAX_KEYS = 10_000;
    private final Clock clock;
    private final Map<String, Bucket> accounts = new HashMap<>();
    private final Map<String, Bucket> addresses = new HashMap<>();
    private Instant nextCleanup = Instant.MIN;

    public LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    public synchronized boolean reserve(String email, String address) {
        Instant now = clock.instant();
        removeExpired(now);
        Bucket account = active(accounts, email, now);
        Bucket ip = active(addresses, address, now);
        if (account.count() >= 5 || ip.count() >= 60
                || (!accounts.containsKey(email) && accounts.size() >= MAX_KEYS)
                || (!addresses.containsKey(address) && addresses.size() >= MAX_KEYS)) {
            return false;
        }
        accounts.put(email, account.increment());
        addresses.put(address, ip.increment());
        return true;
    }

    public synchronized boolean reserveAccount(String email) {
        Instant now = clock.instant();
        removeExpired(now);
        Bucket account = active(accounts, email, now);
        if (account.count() >= 5 || (!accounts.containsKey(email) && accounts.size() >= MAX_KEYS)) {
            return false;
        }
        accounts.put(email, account.increment());
        return true;
    }

    private void removeExpired(Instant now) {
        if (!now.isBefore(nextCleanup)) {
            accounts.values().removeIf(bucket -> !now.isBefore(bucket.until()));
            addresses.values().removeIf(bucket -> !now.isBefore(bucket.until()));
            nextCleanup = now.plusSeconds(30);
        }
    }

    public synchronized void clearAccount(String email) {
        accounts.remove(email);
    }

    private Bucket active(Map<String, Bucket> buckets, String key, Instant now) {
        Bucket previous = buckets.get(key);
        if (previous == null || !now.isBefore(previous.until())) {
            return new Bucket(0, now.plus(WINDOW));
        }
        return previous;
    }

    private record Bucket(int count, Instant until) {
        Bucket increment() {
            return new Bucket(count + 1, until);
        }
    }
}
