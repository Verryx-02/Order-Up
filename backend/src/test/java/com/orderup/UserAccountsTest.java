package com.orderup;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Saves accounts in a real database and reads them again. Every test uses its own email. */
@Tag("issue-32")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class UserAccountsTest {

    private static final String HASH = "a-test-hash";

    private final String email = UUID.randomUUID() + "@example.com";

    @Autowired
    UserAccountRepository accounts;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void aSavedUserIsFoundByEmail() {
        UserAccount saved = accounts.add(email, HASH, Set.of(Role.CUSTOMER, Role.KITCHEN));

        // Capital letters make no difference
        assertThat(accounts.findByEmail(email.toUpperCase(Locale.ROOT))).contains(saved);
        assertThat(saved.email()).isEqualTo(email);
    }

    @Test
    void theDatabaseDoesNotContainTheEmail() {
        long id = accounts.add(email, HASH, Set.of(Role.CUSTOMER)).id();

        Map<String, Object> row = jdbc.queryForMap("select * from users where id = ?", id);

        assertThat(row.toString()).contains(HASH).doesNotContain(email);
    }

    @Test
    void twoUsersCannotHaveTheSameEmail() {
        accounts.add(email, HASH, Set.of(Role.CUSTOMER));
        String sameEmail = email.toUpperCase(Locale.ROOT);
        Set<Role> roles = Set.of(Role.CUSTOMER);

        assertThatThrownBy(() -> accounts.add(sameEmail, HASH, roles))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}