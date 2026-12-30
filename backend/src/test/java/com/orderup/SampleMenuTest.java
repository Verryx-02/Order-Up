package com.orderup;

import java.io.IOException;
import java.util.List;
import java.util.Properties;

import com.orderup.menu.Dish;
import com.orderup.menu.MenuCatalog;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/** The other tests run without the sample menu. This one loads it with the same setting as production. */
@Tag("issue-35")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SampleMenuTest {

    private static final String LOCATIONS = "spring.flyway.locations";

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    Flyway flyway;

    @Autowired
    MenuCatalog menu;

    /** Reads the file of src/main/resources, so these tests fail if db/sample is removed there. */
    @DynamicPropertySource
    static void useTheLocationsOfProduction(DynamicPropertyRegistry registry) throws IOException {
        Properties production = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"));
        registry.add(LOCATIONS, () -> production.getProperty(LOCATIONS));
    }

    @Test
    void everyCategoryHasDishes() {
        assertThat(names("select name from categories")).isNotEmpty();
        assertThat(names("select name from categories where id not in (select category_id from dishes)")).isEmpty();
    }

    @Test
    void everyDishHasIngredients() {
        assertThat(menu.findAll()).hasSameSizeAs(names("select name from dishes"));
        assertThat(menu.findAll()).filteredOn(dish -> dish.ingredients().isEmpty()).extracting(Dish::name).isEmpty();
    }

    @Test
    void thePriceStaysAboveZeroWithAllTheDiscounts() {
        assertThat(names("select name from dishes")).isNotEmpty();

        // In each group, the customer takes the biggest discounts, as many as the maximum allows
        assertThat(names("""
                select dishes.name
                from dishes
                join option_groups on option_groups.dish_id = dishes.id
                join (select group_id, price_difference,
                             row_number() over (partition by group_id order by price_difference) as place
                      from dish_options
                      where price_difference < 0) as discounts on discounts.group_id = option_groups.id
                where max_choices is null or place <= max_choices
                group by dishes.id
                having dishes.price + sum(price_difference) <= 0""")).isEmpty();
    }

    @Test
    void thereAreDishesWithUnknownAllergensAndWithNone() {
        assertThat(names("select name from dishes where allergens is null")).as("Not declared").isNotEmpty();
        assertThat(names("select name from dishes where allergens = '{}'")).as("None").isNotEmpty();
    }

    @Test
    void thereIsAnExampleOfEveryKindOfOption() {
        assertThat(names("""
                select dish_options.name
                from dish_options
                join option_groups on option_groups.id = group_id
                where default_name is not null""")).as("Takes the place of the default").isNotEmpty();
        assertThat(names("select name from option_groups where max_choices > 1")).as("More than one").isNotEmpty();
        assertThat(names("select name from dish_options where price_difference = 0")).as("Free").isNotEmpty();
        assertThat(names("select name from dish_options where price_difference < 0")).as("Discount").isNotEmpty();
    }

    @Test
    @DirtiesContext // the next test starts again from a new database
    void theChangesOfTheManagerStayWhenFlywayRunsAgain() {
        List<String> dishes = names("select name from dishes order by id");
        String changed = dishes.getFirst();
        String deleted = dishes.getLast();
        jdbc.update("update dishes set price = 99.99 where name = ?", changed);
        jdbc.update("delete from dishes where name = ?", deleted);

        flyway.migrate();

        assertThat(names("select name from dishes where price = 99.99")).containsExactly(changed);
        assertThat(names("select name from dishes")).hasSize(dishes.size() - 1).doesNotContain(deleted);
    }

    private List<String> names(String sql) {
        return jdbc.queryForList(sql, String.class);
    }
}
