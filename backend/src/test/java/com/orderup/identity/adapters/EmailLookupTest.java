package com.orderup.identity.adapters;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("issue-32")
class EmailLookupTest {

    private final EmailLookup lookup = new EmailLookup("a".repeat(64));

    @Test
    void theSameEmailAlwaysGivesTheSameValue() {
        assertThat(lookup.hash("Anna@Example.com")).isEqualTo(lookup.hash("anna@example.com"));
    }

    @Test
    void anotherEmailOrAnotherKeyGivesAnotherValue() {
        String value = lookup.hash("anna@example.com");

        assertThat(lookup.hash("ben@example.com")).isNotEqualTo(value);
        assertThat(new EmailLookup("b".repeat(64)).hash("anna@example.com")).isNotEqualTo(value);
    }

    @Test
    void aKeyWithTheWrongLengthIsRefused() {
        assertThatThrownBy(() -> new EmailLookup("abcd")).isInstanceOf(IllegalArgumentException.class);
    }
}