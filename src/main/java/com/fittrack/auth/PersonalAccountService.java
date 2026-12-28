package com.fittrack.auth;

import java.time.Clock;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
final class PersonalAccountService {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final LoginAttempts confirmations = new LoginAttempts(Clock.systemUTC());

    PersonalAccountService(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    boolean isCurrent(AccountPrincipal principal) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM accounts WHERE email = ? AND authentication_version = ? AND enabled)
                """, Boolean.class, principal.getUsername(), principal.authenticationVersion()));
    }

    Optional<AccountDetails> details(AccountPrincipal principal) {
        return jdbc.query("""
                SELECT email, email_verified FROM accounts
                WHERE email = ? AND authentication_version = ? AND enabled
                """, (row, index) -> new AccountDetails(row.getString("email"), row.getBoolean("email_verified")),
                principal.getUsername(), principal.authenticationVersion()).stream().findFirst();
    }

    PasswordChange changePassword(AccountPrincipal principal, String current, String next, String confirmation) {
        if (current == null || current.isEmpty() || current.length() > 256
                || !AccountService.validPassword(next) || !next.equals(confirmation) || next.equals(current)) {
            return PasswordChange.INVALID;
        }
        String email = principal.getUsername();
        String hash = jdbc.query("""
                SELECT password_hash FROM accounts WHERE email = ? AND authentication_version = ? AND enabled
                """, (row, index) -> row.getString(1), email, principal.authenticationVersion())
                .stream().findFirst().orElse(null);
        if (hash == null) {
            return PasswordChange.STALE;
        }
        if (!confirmations.reserveAccount(email)) {
            return PasswordChange.LIMITED;
        }
        if (!encoder.matches(current, hash)) {
            return PasswordChange.INVALID;
        }
        int changed = jdbc.update("""
                UPDATE accounts SET password_hash = ?, authentication_version = authentication_version + 1
                WHERE email = ? AND authentication_version = ? AND enabled
                """, encoder.encode(next), email, principal.authenticationVersion());
        if (changed == 0) {
            return PasswordChange.STALE;
        }
        confirmations.clearAccount(email);
        return PasswordChange.CHANGED;
    }

    record AccountDetails(String email, boolean emailVerified) {}

    enum PasswordChange { CHANGED, INVALID, LIMITED, STALE }
}
