package com.orderup.identity.adapters;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("issue-32")
class PepperedPasswordEncoderTest {

    private static final String PASSWORD = "my cat likes pizza";

    private final PepperedPasswordEncoder encoder = new PepperedPasswordEncoder("a".repeat(64));

    @Test
    void onlyTheRightPasswordMatches() {
        String hash = encoder.encode(PASSWORD);

        assertThat(encoder.matches(PASSWORD, hash)).isTrue();
        assertThat(encoder.matches("my dog likes pizza", hash)).isFalse();
    }

    /** If this test fails, PepperedPasswordEncoder was changed, and the saved passwords do not work any more. */
    @Test
    void aSavedPasswordStillMatches() {
        String saved = "$argon2id$v=19$m=19456,t=2,p=1$6BuIJ5tqDjA7hd+s5S9C2w$2dm8idW1E1zBc5pJ3H6Fto3cL+aF4/gaJnqjR25CzkE"; // h

        assertThat(encoder.matches(PASSWORD, saved)).isTrue();
    }

    @Test
    void thePasswordDoesNotMatchWithAnotherPepper() {
        String hash = encoder.encode(PASSWORD);
        PepperedPasswordEncoder other = new PepperedPasswordEncoder("b".repeat(64));

        assertThat(other.matches(PASSWORD, hash)).isFalse();
    }

    @Test
    void theHashUsesArgon2idWithTheSettingsOfOwasp() {
        assertThat(encoder.encode(PASSWORD)).startsWith("$argon2id$v=19$m=19456,t=2,p=1$");
    }

    @Test
    void aPepperWithTheWrongLengthIsRefused() {
        assertThatThrownBy(() -> new PepperedPasswordEncoder("abcd")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void whenTheWaitingLineIsFullTheNextLoginsAreRefused() throws Exception {
        String hash = encoder.encode(PASSWORD);
        Callable<Boolean> login = () -> encoder.matches(PASSWORD, hash);

        try (ExecutorService logins = Executors.newFixedThreadPool(200)) {
            List<Future<Boolean>> results = logins.invokeAll(Collections.nCopies(200, login));

            // 2 are hashing and 50 are waiting, so at least 52 of the 200 must work
            assertThat(results.stream().filter(result -> result.state() == Future.State.FAILED).count())
                    .isBetween(1L, 148L);
        }

        // Afterwards there is place again
        assertThat(encoder.matches(PASSWORD, hash)).isTrue();
    }
}