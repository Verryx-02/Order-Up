package com.orderup;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** The names of the migration files must be V, date and time, two underscores, what the file does. */
class MigrationNamesTest {

    static final String EXAMPLE = "V2026.12.23.14.30__create_dishes.sql";
    static final Path RESOURCES = Path.of("src/main/resources");

    static final Pattern NAME = Pattern.compile(
            "V(\\d{4}\\.\\d{2}\\.\\d{2}\\.\\d{2}\\.\\d{2})__[a-z][a-z0-9]*(_[a-z0-9]+)*\\.sql");

    // STRICT rejects dates that do not exist: by default Java turns 31 February into 28 February
    static final DateTimeFormatter DATE_AND_TIME =
            DateTimeFormatter.ofPattern("uuuu.MM.dd.HH.mm").withResolverStyle(ResolverStyle.STRICT);

    @ParameterizedTest
    @ValueSource(strings = {"db/migration", "db/sample"})
    void migrationFilesFollowTheNamingConvention(String folder) throws IOException {
        List<String> names;
        try (Stream<Path> files = Files.walk(RESOURCES.resolve(folder))) {
            names = files.filter(Files::isRegularFile).map(file -> file.getFileName().toString())
                    // Hidden files, such as the .DS_Store of macOS: Git and Flyway ignore them
                    .filter(name -> !name.startsWith("."))
                    .toList();
        }

        // Without files this test would check nothing, for example after the folder is moved
        assertThat(names).as("Migration files in " + folder).isNotEmpty();
        assertThat(names).filteredOn(name -> !isValid(name))
                .as("Migration files with a wrong name or an impossible date. Correct example: " + EXAMPLE)
                .isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            EXAMPLE,
            "V2028.02.29.00.00__add_tip_to_orders.sql", // 2028 is a leap year
            "V2026.12.31.23.59__drop_table2.sql"
    })
    void acceptsGoodNames(String name) {
        assertThat(isValid(name)).as(name).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "V6__x.sql",                                // only a number
            "V2026.12.23__create_dishes.sql",           // no time
            "V2026.2.23.14.30__create_dishes.sql",      // month with one digit
            "V2026.02.31.14.30__create_dishes.sql",     // 31 February
            "V2026.12.23.25.30__create_dishes.sql",     // hour 25
            "v2026.12.23.14.30__create_dishes.sql",     // lowercase v
            "V2026.12.23.14.30_create_dishes.sql",      // one underscore before the description
            "V2026.12.23.14.30___create_dishes.sql",    // three underscores
            "V2026.12.23.14.30__create__dishes.sql",    // two underscores inside the description
            "V2026.12.23.14.30__Create_Dishes.sql",     // uppercase letters
            "V2026.12.23.14.30__create-dishes.sql",     // dash
            "V2026.12.23.14.30__2_dishes.sql",          // starts with a digit
            "V2026.12.23.14.30__.sql",                  // no description
            "V2026.12.23.14.30__create_dishes.SQL",
            "V2026.12.23.14.30__create_dishes.txt"
    })
    void rejectsBadNames(String name) {
        assertThat(isValid(name)).as(name).isFalse();
    }

    private static boolean isValid(String name) {
        Matcher matcher = NAME.matcher(name);
        if (!matcher.matches()) {
            return false;
        }
        try {
            LocalDateTime.parse(matcher.group(1), DATE_AND_TIME);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
