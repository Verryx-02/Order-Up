package com.orderup.identity.adapters;

import java.util.Locale;
import java.util.Set;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccountRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates one user for each role, for example kitchen@orderup.test, to try the app by hand.
 * Only with the profile "local": the password is public, so these users must never exist in production.
 */
@Component
@Profile("local")
// SonarQube warns about the password in the code. It is public on purpose, see above
@SuppressWarnings({"java:S2068", "java:S6437"})
class TestUsers implements ApplicationRunner {

    private static final String PASSWORD = "order-up";

    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    TestUsers(UserAccountRepository accounts, PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (Role role : Role.values()) {
            String email = role.name().toLowerCase(Locale.ROOT) + "@orderup.test";
            if (accounts.findByEmail(email).isEmpty()) {
                accounts.add(email, passwordEncoder.encode(PASSWORD), Set.of(role));
            }
        }
    }
}