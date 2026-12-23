package com.orderup;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Here the test users themselves are what we promised, so this test looks at them on purpose. */
@Tag("issue-32")
@SpringBootTest
@ActiveProfiles("local")
@Import(TestcontainersConfiguration.class)
class TestUsersTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void thereIsATestUserForEachRole() {
        List<String> roles = jdbc.queryForList("""
                select r.role from users u join user_roles r on r.user_id = u.id
                where u.email = lower(r.role) || '@orderup.test'
                """, String.class);

        assertThat(roles).containsExactlyInAnyOrder("CUSTOMER", "MANAGER", "KITCHEN", "COLLECTION");
    }
}