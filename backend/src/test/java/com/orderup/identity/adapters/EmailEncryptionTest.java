package com.orderup.identity.adapters;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("issue-32")
class EmailEncryptionTest {

    private static final String EMAIL = "anna@example.com";

    private final EmailEncryption encryption = new EmailEncryption("a".repeat(64));

    @Test
    void anEncryptedEmailCanBeReadAgain() {
        assertThat(encryption.decrypt(encryption.encrypt(EMAIL))).isEqualTo(EMAIL);
    }

    /** If this test fails, EmailEncryption was changed, and the saved emails cannot be read any more. */
    @Test
    void aSavedEmailCanStillBeRead() {
        EncryptedEmail saved = new EncryptedEmail(
                "262e483a82d28fbdb072d24d7cee89d7", // s
                "be33123a6320cc7eec4536c2", // n
                "46ba649e26ee4b6aa898bddddd64e4c173291ccc4ec0d0362984836eae28692a"); // c

        assertThat(encryption.decrypt(saved)).isEqualTo(EMAIL);
    }

    @Test
    void theSameEmailIsEncryptedDifferentlyEveryTime() {
        EncryptedEmail first = encryption.encrypt(EMAIL);
        EncryptedEmail second = encryption.encrypt(EMAIL);

        assertThat(second.salt()).isNotEqualTo(first.salt());
        assertThat(second.nonce()).isNotEqualTo(first.nonce());
        assertThat(second.ciphertext()).isNotEqualTo(first.ciphertext());
    }

    @Test
    void anotherMasterKeyCannotReadTheEmail() {
        EncryptedEmail encrypted = encryption.encrypt(EMAIL);
        EmailEncryption other = new EmailEncryption("b".repeat(64));

        assertThatThrownBy(() -> other.decrypt(encrypted)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void aKeyWithTheWrongLengthIsRefused() {
        assertThatThrownBy(() -> new EmailEncryption("abcd")).isInstanceOf(IllegalArgumentException.class);
    }
}