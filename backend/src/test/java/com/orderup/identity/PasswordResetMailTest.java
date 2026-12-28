package com.orderup.identity;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that the secret in a reset email does not leak. */
class PasswordResetMailTest {

    /**
     * The printed text has neither the token nor the email address. A record prints all its values by default, so a
     * single log line would be enough to let someone else choose a new password.
     */
    @Test
    void theTextShowsNeitherTheTokenNorTheEmail() {
        var mail = new PasswordResetMail("anna@example.com", "secret-token", Instant.parse("2026-12-28T12:00:00Z"));

        assertThat(mail.toString()).isEqualTo("PasswordResetMail[validUntil=2026-12-28T12:00:00Z]");
    }
}
