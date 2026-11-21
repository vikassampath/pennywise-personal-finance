package com.fintrack.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

class PasswordSecurityTests {
    @Test
    void hashesPasswordsWithArgon2idAndDoesNotReuseHashes() {
        var encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        String first = encoder.encode("correct horse battery staple");
        String second = encoder.encode("correct horse battery staple");

        assertThat(first).startsWith("$argon2id$");
        assertThat(first).isNotEqualTo(second);
        assertThat(encoder.matches("correct horse battery staple", first)).isTrue();
        assertThat(encoder.matches("wrong password", first)).isFalse();
    }
}
