package com.fittrack.auth;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

final class AccountPrincipal extends User {
    private final long authenticationVersion;

    AccountPrincipal(String email, String hash, String role, boolean enabled, long authenticationVersion) {
        super(email, hash, enabled, true, true, true, AuthorityUtils.createAuthorityList("ROLE_" + role));
        this.authenticationVersion = authenticationVersion;
    }

    long authenticationVersion() {
        return authenticationVersion;
    }
}
