package com.orderup;

import com.orderup.identity.core.RegistrationProblem;
import com.orderup.identity.core.RegistrationRules;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks only the rules, without Spring and without the database. */
@Tag("issue-49")
class RegistrationRulesTest {

    private static final String EMAIL = "anna@example.com";
    private static final String PASSWORD = "my cat likes pizza";

    @Test
    void aGoodEmailAndPasswordAreAccepted() {
        assertThat(RegistrationRules.check(EMAIL, PASSWORD)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "anna", "anna@example", "@example.com", "an na@example.com"})
    void aWrongEmailIsRefused(String email) {
        assertThat(RegistrationRules.check(email, PASSWORD)).contains(RegistrationProblem.INVALID_EMAIL);
    }

    @Test
    void anEmailHasAtMost100Characters() {
        String ending = "@example.com";

        assertThat(RegistrationRules.check("a".repeat(88) + ending, PASSWORD)).isEmpty();
        assertThat(RegistrationRules.check("a".repeat(89) + ending, PASSWORD))
                .contains(RegistrationProblem.INVALID_EMAIL);
    }

    @Test
    void aPasswordHasAtLeast15Characters() {
        assertThat(RegistrationRules.check(EMAIL, "a".repeat(15))).isEmpty();
        assertThat(RegistrationRules.check(EMAIL, "a".repeat(14)))
                .contains(RegistrationProblem.PASSWORD_TOO_SHORT);
    }

    @Test
    void aPasswordHasAtMost72Bytes() {
        assertThat(RegistrationRules.check(EMAIL, "a".repeat(72))).isEmpty();
        assertThat(RegistrationRules.check(EMAIL, "a".repeat(73)))
                .contains(RegistrationProblem.PASSWORD_TOO_LONG);
        // 37 letters, but 74 bytes
        assertThat(RegistrationRules.check(EMAIL, "ä".repeat(37)))
                .contains(RegistrationProblem.PASSWORD_TOO_LONG);
    }
}