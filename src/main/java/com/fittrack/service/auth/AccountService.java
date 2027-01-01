package com.fittrack.service.auth;

import com.fittrack.repository.account.AccountRepository;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public final class AccountService implements UserDetailsService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?\\.[a-z]{2,}$");

    private final AccountRepository repository;
    private final PasswordEncoder encoder;

    AccountService(AccountRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    public boolean register(String email, String password, String confirmation) {
        String normalized = normalizeEmail(email);
        if (normalized.length() > 254 || !EMAIL.matcher(normalized).matches()
                || password == null || !password.equals(confirmation)) {
            return false;
        }
        if (!validNewPassword(password)) {
            return false;
        }

        String hash = encoder.encode(password);
        try {
            repository.insert(normalized, hash);
        } catch (DuplicateKeyException ignored) {
            // Concurrent and subsequent registrations get the same public response.
        }
        return true;
    }

    private static final Pattern REGISTRATION_SYMBOL = Pattern.compile("[\\p{P}\\p{S}]");

    public static boolean validNewPassword(String password) {
        if (password == null || password.length() > 256) return false;
        int length = password.codePointCount(0, password.length());
        return length >= 8 && length <= 128 && password.codePoints().anyMatch(Character::isDigit)
                && REGISTRATION_SYMBOL.matcher(password).find();
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        String normalized = normalizeEmail(email);
        return repository.find(normalized)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }
}
