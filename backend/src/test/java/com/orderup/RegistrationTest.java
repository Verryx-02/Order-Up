package com.orderup;

import java.util.Locale;
import java.util.UUID;

import com.orderup.identity.core.RegistrationProblem;
import com.orderup.identity.core.RegistrationService;
import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

/** Creates new accounts. Every test uses its own email. */
@Tag("issue-49")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RegistrationTest {

    private static final String PASSWORD = "my cat likes pizza";
    
    @Autowired
    UserAccountRepository accounts;

    @Autowired
    RegistrationService registration;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void aNewAccountIsACustomer() {
        String email = "Anna-" + UUID.randomUUID() + "@example.com";

        long id = accounts.addCustomer(email, "a-test-hash").id();

        UserAccount saved = accounts.findById(id).orElseThrow();
        assertThat(saved.email()).isEqualTo(email.toLowerCase(Locale.ROOT));
        assertThat(saved.roles()).containsExactly(Role.CUSTOMER);
    }

    @Test
    void aCustomerRegistersAndOnlyTheHashIsSaved() {
        String email = UUID.randomUUID() + "@example.com";

        assertThat(registration.register(email, PASSWORD)).isEmpty();

        String savedHash = accounts.findByEmail(email).orElseThrow().passwordHash();
        assertThat(savedHash).doesNotContain(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, savedHash)).isTrue();
    }

    @Test
    void anEmailCanBeUsedOnlyOnce() {
        String email = UUID.randomUUID() + "@example.com";
        registration.register(email, PASSWORD);

        assertThat(registration.register(email.toUpperCase(Locale.ROOT), PASSWORD))
                .contains(RegistrationProblem.EMAIL_ALREADY_USED);
    }

    @Test
    void aRefusedCustomerIsNotSaved() {
        String email = UUID.randomUUID() + "@example.com";

        assertThat(registration.register(email, "too short"))
                .contains(RegistrationProblem.PASSWORD_TOO_SHORT);

        assertThat(accounts.findByEmail(email)).isEmpty();
    }
}