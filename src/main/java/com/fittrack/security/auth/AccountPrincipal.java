package com.fittrack.security.auth;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

public final class AccountPrincipal extends User {
    private final long authenticationVersion;

    public AccountPrincipal(String email, String hash, String role, boolean enabled, long authenticationVersion) {
        super(email, hash, enabled, true, true, true, AuthorityUtils.createAuthorityList("ROLE_" + role));
        this.authenticationVersion = authenticationVersion;
    }

    public long authenticationVersion() {
        return authenticationVersion;
    }
}
