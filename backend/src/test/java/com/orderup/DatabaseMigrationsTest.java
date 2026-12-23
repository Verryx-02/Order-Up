package com.orderup;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DatabaseMigrationsTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void flywayCreatesTheEventTableWhenTheBackendStarts() {
        // Flyway writes here every migration it has run
        List<String> applied = jdbc.queryForList(
                "select script from flyway_schema_history where success", String.class);
        assertThat(applied).contains("V2026.12.23.13.49__create_event_publication.sql");

        // The table where Spring Modulith keeps the events between modules
        Boolean eventTableExists = jdbc.queryForObject(
                "select to_regclass('event_publication') is not null", Boolean.class);
        assertThat(eventTableExists).isTrue();
    }
}
