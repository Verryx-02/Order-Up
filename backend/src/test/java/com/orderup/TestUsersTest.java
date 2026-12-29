package com.orderup;

import java.util.Locale;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Here the test users themselves are what we promised, so this test looks at them on purpose. */
@Tag("issue-32")
@SpringBootTest
@ActiveProfiles("local")
@Import(TestcontainersConfiguration.class)
class TestUsersTest {

    @Autowired
    UserAccountRepository accounts;

    @Test
    void thereIsATestUserForEachRole() {
        for (Role role : Role.values()) {
            UserAccount user = accounts.findByEmail(role.name().toLowerCase(Locale.ROOT) + "@orderup.test").orElseThrow();
            assertThat(user.roles()).containsExactly(role);
        }
    }
}