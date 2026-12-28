package com.orderup.identity.adapters;

import java.util.UUID;

import com.orderup.TestcontainersConfiguration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/** The limit itself is tested with real logins, in LoginTest. */
@Tag("issue-32")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LoginAttemptsTest {

    @Autowired
    LoginAttempts attempts;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void rowsAreDeletedAfter24Hours() {
        String oldRow = addRow("25 hours");
        String newRow = addRow("23 hours");

        attempts.deleteOldRows();

        assertThat(jdbc.queryForList("select email_lookup from login_attempts", String.class))
                .contains(newRow)
                .doesNotContain(oldRow);
    }

    private String addRow(String age) {
        String emailLookup = UUID.randomUUID().toString();
        jdbc.update("""
                insert into login_attempts (email_lookup, attempts, last_attempt_at)
                values (?, 1, now() - ?::interval)
                """, emailLookup, age);
        return emailLookup;
    }
}