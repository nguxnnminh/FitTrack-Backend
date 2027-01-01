package com.fittrack.service.account;

import com.fittrack.service.auth.AccountService;
import com.fittrack.dto.account.AccountDetails;
import com.fittrack.security.auth.AccountPrincipal;
import com.fittrack.security.auth.LoginAttempts;
import com.fittrack.repository.account.AccountRepository;

import java.time.Clock;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public final class PersonalAccountService {
    private final AccountRepository repository;
    private final PasswordEncoder encoder;
    private final LoginAttempts confirmations = new LoginAttempts(Clock.systemUTC());

    PersonalAccountService(AccountRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public boolean isCurrent(AccountPrincipal principal) {
        return repository.isCurrent(principal);
    }

    public Optional<AccountDetails> details(AccountPrincipal principal) {
        return repository.details(principal);
    }

    public PasswordChange changePassword(AccountPrincipal principal, String current, String next, String confirmation) {
        if (current == null || current.isEmpty() || current.length() > 256
                || !AccountService.validNewPassword(next) || !next.equals(confirmation) || next.equals(current)) {
            return PasswordChange.INVALID;
        }
        String email = principal.getUsername();
        String hash = repository.passwordHash(principal);
        if (hash == null) {
            return PasswordChange.STALE;
        }
        if (!confirmations.reserveAccount(email)) {
            return PasswordChange.LIMITED;
        }
        if (!encoder.matches(current, hash)) {
            return PasswordChange.INVALID;
        }
        int changed = repository.updatePassword(principal, encoder.encode(next));
        if (changed == 0) {
            return PasswordChange.STALE;
        }
        confirmations.clearAccount(email);
        return PasswordChange.CHANGED;
    }

    public enum PasswordChange { CHANGED, INVALID, LIMITED, STALE }
}
