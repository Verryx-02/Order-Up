package com.orderup.identity.adapters;

import java.util.Set;

import com.orderup.identity.core.Role;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("issue-32")
class UserEntityTest {

    @Test
    void thePartsOfAnEncryptedEmailAreNotMixedUp() {
        EncryptedEmail email = new EncryptedEmail("a-salt", "a-nonce", "a-ciphertext");

        UserEntity user = new UserEntity("a-lookup-value", email, "a-test-hash", Set.of(Role.CUSTOMER));

        assertThat(user.getEncryptedEmail()).isEqualTo(email);
    }
}