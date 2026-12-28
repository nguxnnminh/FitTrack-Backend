package com.fittrack.auth;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
final class AccountService implements UserDetailsService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?\\.[a-z]{2,}$");

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    AccountService(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    boolean register(String email, String password, String confirmation) {
        String normalized = normalizeEmail(email);
        if (normalized.length() > 254 || !EMAIL.matcher(normalized).matches()
                || password == null || !password.equals(confirmation)) {
            return false;
        }
        if (!validPassword(password)) {
            return false;
        }

        String hash = encoder.encode(password);
        try {
            jdbc.update("INSERT INTO accounts (email, password_hash, role) VALUES (?, ?, 'USER')",
                    normalized, hash);
        } catch (DuplicateKeyException ignored) {
            // Concurrent and subsequent registrations get the same public response.
        }
        return true;
    }

    static boolean validPassword(String password) {
        if (password == null || password.length() > 256) {
            return false;
        }
        int length = password.codePointCount(0, password.length());
        return length >= 15 && length <= 128;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        String normalized = normalizeEmail(email);
        return jdbc.query("SELECT email, password_hash, role, enabled, authentication_version FROM accounts WHERE email = ?",
                (row, index) -> new AccountPrincipal(row.getString("email"), row.getString("password_hash"),
                        row.getString("role"), row.getBoolean("enabled"), row.getLong("authentication_version")),
                normalized)
                .stream().findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }
}
