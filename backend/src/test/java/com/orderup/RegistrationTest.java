package com.orderup;

import java.util.Locale;
import java.util.UUID;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

/** Creates new accounts. Every test uses its own email. */
@Tag("issue-49")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RegistrationTest {

    @Autowired
    UserAccountRepository accounts;

    @Test
    void aNewAccountIsACustomer() {
        String email = "Anna-" + UUID.randomUUID() + "@example.com";

        long id = accounts.addCustomer(email, "a-test-hash").id();

        UserAccount saved = accounts.findById(id).orElseThrow();
        assertThat(saved.email()).isEqualTo(email.toLowerCase(Locale.ROOT));
        assertThat(saved.roles()).containsExactly(Role.CUSTOMER);
    }
}