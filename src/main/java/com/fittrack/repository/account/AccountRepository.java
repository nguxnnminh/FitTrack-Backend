package com.fittrack.repository.account;


import com.fittrack.dto.account.AccountDetails;
import com.fittrack.security.auth.AccountPrincipal;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {
    private final JdbcTemplate jdbc;

    AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String email, String hash) {
        jdbc.update("INSERT INTO accounts (email, password_hash, role) VALUES (?, ?, 'USER')", email, hash);
    }

    public Optional<AccountPrincipal> find(String normalized) {
        return jdbc.query("SELECT email, password_hash, role, enabled, authentication_version FROM accounts WHERE email = ?",
                (row, index) -> new AccountPrincipal(row.getString("email"), row.getString("password_hash"),
                        row.getString("role"), row.getBoolean("enabled"), row.getLong("authentication_version")),
                normalized)
                .stream().findFirst();
    }

    public boolean isCurrent(AccountPrincipal principal) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM accounts WHERE email = ? AND authentication_version = ? AND enabled)
                """, Boolean.class, principal.getUsername(), principal.authenticationVersion()));
    }

    public Optional<AccountDetails> details(AccountPrincipal principal) {
        return jdbc.query("""
                SELECT email, email_verified FROM accounts
                WHERE email = ? AND authentication_version = ? AND enabled
                """, (row, index) -> new AccountDetails(row.getString("email"), row.getBoolean("email_verified")),
                principal.getUsername(), principal.authenticationVersion()).stream().findFirst();
    }

    public String passwordHash(AccountPrincipal principal) {
        String email = principal.getUsername();
        return jdbc.query("""
                SELECT password_hash FROM accounts WHERE email = ? AND authentication_version = ? AND enabled
                """, (row, index) -> row.getString(1), email, principal.authenticationVersion())
                .stream().findFirst().orElse(null);
    }

    public int updatePassword(AccountPrincipal principal, String hash) {
        String email = principal.getUsername();
        return jdbc.update("""
                UPDATE accounts SET password_hash = ?, authentication_version = authentication_version + 1
                WHERE email = ? AND authentication_version = ? AND enabled
                """, hash, email, principal.authenticationVersion());
    }
}
