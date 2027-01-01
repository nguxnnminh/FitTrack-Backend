package com.fittrack.auth;

import com.fittrack.service.auth.AccountService;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationPasswordTests {
    @Test
    void validatesUnicodeLengthAndCharacterClasses() {
        assertThat(AccountService.validNewPassword("aaaaa1!")).isFalse();
        assertThat(AccountService.validNewPassword("aaaaaa1!")).isTrue();
        assertThat(AccountService.validNewPassword("😀".repeat(126) + "٣!")).isTrue();
        assertThat(AccountService.validNewPassword("😀".repeat(127) + "1!")).isFalse();
        assertThat(AccountService.validNewPassword("aaaaaaaa1 ")).isFalse();
        assertThat(AccountService.validNewPassword("aaaaaaaa!")).isFalse();
    }
}
