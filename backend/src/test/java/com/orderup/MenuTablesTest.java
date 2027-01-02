package com.orderup;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The rules of the menu that the database itself enforces. Every test is undone at its end. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class MenuTablesTest {

    private static final Pattern QUOTED = Pattern.compile("'([^']+)'");

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void allergensLeftOutAreNotDeclared() {
        long dish = addDish(addCategory("Pizza"), "Margherita");
        long option = addOption(addGroup(dish, "Extras", null, null), "Olives", "0.80");

        assertThat(allergens("dishes", "allergens", dish)).isNull();
        assertThat(allergens("dish_options", "added_allergens", option)).isNull();
    }

    @Test
    void noAllergensIsDifferentFromNotDeclared() {
        long dish = addDish(addCategory("Pizza"), "Margherita");
        long option = addOption(addGroup(dish, "Extras", null, null), "Olives", "0.80");

        jdbc.update("update dishes set allergens = '{}' where id = ?", dish);
        jdbc.update("update dish_options set added_allergens = '{}' where id = ?", option);

        assertThat(allergens("dishes", "allergens", dish)).isEqualTo("{}");
        assertThat(allergens("dish_options", "added_allergens", option)).isEqualTo("{}");
    }

    @Test
    void aDishCannotHaveAnUnknownAllergen() {
        long dish = addDish(addCategory("Pizza"), "Margherita");

        assertRefused("dishes_allergens_known",
                () -> jdbc.update("update dishes set allergens = '{MILK,CHEESE}' where id = ?", dish));
    }

    @Test
    void anOptionCannotAddAnUnknownAllergen() {
        long dish = addDish(addCategory("Pizza"), "Margherita");
        long option = addOption(addGroup(dish, "Extras", null, null), "Olives", "0.80");

        assertRefused("dish_options_allergens_known",
                () -> jdbc.update("update dish_options set added_allergens = '{CHEESE}' where id = ?", option));
    }

    @ParameterizedTest
    @CsvSource({
            "dishes,       meat",
            "dishes,       spiciness",
            "dishes,       serving_temperature",
            "dish_options, added_meat"
    })
    void onlyTheKnownValuesAreAccepted(String table, String column) {
        long dish = addDish(addCategory("Pizza"), "Margherita");
        addOption(addGroup(dish, "Extras", null, null), "Olives", "0.80");

        assertRefused(table + "_" + column + "_check",
                () -> jdbc.update("update " + table + " set " + column + " = 'MAYBE'"));
    }

    /** With a value that Java does not know, a single dish would make the whole menu answer 500. */
    @ParameterizedTest
    @CsvSource({
            "dishes_allergens_known,           com.orderup.menu.Allergen",
            "dish_options_allergens_known,     com.orderup.menu.Allergen",
            "dishes_meat_check,                com.orderup.menu.MeatContent",
            "dish_options_added_meat_check,    com.orderup.menu.MeatContent",
            "dishes_spiciness_check,           com.orderup.menu.Spiciness",
            "dishes_serving_temperature_check, com.orderup.menu.ServingTemperature"
    })
    void theDatabaseAcceptsExactlyTheValuesThatJavaKnows(String rule, Class<? extends Enum<?>> javaValues) {
        String definition = jdbc.queryForObject("select pg_get_constraintdef(oid) from pg_constraint where conname = ?",
                String.class, rule);

        List<String> knownValues = Stream.of(javaValues.getEnumConstants()).map(Enum::name).toList();
        assertThat(QUOTED.matcher(definition).results().map(value -> value.group(1)))
                .containsExactlyInAnyOrderElementsOf(knownValues);
    }

    @Test
    void aDishCannotBeFree() {
        long dish = addDish(addCategory("Pizza"), "Margherita");

        assertRefused("dishes_price_check", () -> jdbc.update("update dishes set price = 0 where id = ?", dish));
    }

    @Test
    void twoCategoriesCannotHaveTheSameName() {
        addCategory("Pizza");

        assertRefused("categories_name_key", () -> addCategory("Pizza"));
    }

    @Test
    void twoDishesCannotHaveTheSameNameEvenInDifferentCategories() {
        addDish(addCategory("Pizza"), "Special of the day");
        long pasta = addCategory("Pasta");

        assertRefused("dishes_name_key", () -> addDish(pasta, "Special of the day"));
    }

    @Test
    void twoGroupsOfADishCannotHaveTheSameName() {
        long dish = addDish(addCategory("Pizza"), "Margherita");
        addGroup(dish, "Extras", null, null);

        assertRefused("option_groups_dish_id_name_key", () -> addGroup(dish, "Extras", null, null));
    }

    @Test
    void twoOptionsOfAGroupCannotHaveTheSameName() {
        long group = addGroup(addDish(addCategory("Pizza"), "Margherita"), "Extras", null, null);
        addOption(group, "Olives", "0.80");

        assertRefused("dish_options_group_id_name_key", () -> addOption(group, "Olives", "1.00"));
    }

    @Test
    void theMaximumOfAGroupCannotBeZero() {
        long dish = addDish(addCategory("Pizza"), "Margherita");

        assertRefused("option_groups_max_choices_check", () -> addGroup(dish, "Extras", 0, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"3", "no limit"})
    void aDefaultNameIsRefusedWhenTheCustomerCanChooseMoreOptions(String maximum) {
        Integer maxChoices = maximum.equals("no limit") ? null : Integer.valueOf(maximum);
        long dish = addDish(addCategory("Pizza"), "Margherita");

        assertRefused("option_groups_check", () -> addGroup(dish, "Size", maxChoices, "Regular"));
    }

    @Test
    void aDefaultNameIsAcceptedWhenTheCustomerCanChooseOnlyOneOption() {
        long dish = addDish(addCategory("Pizza"), "Margherita");

        long group = addGroup(dish, "Size", 1, "Regular");

        assertThat(jdbc.queryForObject("select default_name from option_groups where id = ?", String.class, group))
                .isEqualTo("Regular");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "-1.50"})
    void anOptionCanCostNothingOrLowerThePrice(String difference) {
        long group = addGroup(addDish(addCategory("Pizza"), "Margherita"), "Size", 1, null);

        long option = addOption(group, "Small", difference);

        assertThat(jdbc.queryForObject("select price_difference from dish_options where id = ?", BigDecimal.class, option))
                .isEqualTo(difference);
    }

    @Test
    void aCategoryWithDishesCannotBeDeleted() {
        long category = addCategory("Pizza");
        addDish(category, "Margherita");

        assertRefused("dishes_category_id_fkey", () -> jdbc.update("delete from categories where id = ?", category));
    }

    @Test
    void deletingADishDeletesItsGroupsAndOptions() {
        long dish = addDish(addCategory("Pizza"), "Margherita");
        addOption(addGroup(dish, "Extras", null, null), "Olives", "0.80");

        jdbc.update("delete from dishes where id = ?", dish);

        assertThat(jdbc.queryForObject("select count(*) from option_groups", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from dish_options", Integer.class)).isZero();
    }

    private long addCategory(String name) {
        return jdbc.queryForObject("insert into categories (name, position) values (?, 1) returning id",
                Long.class, name);
    }

    /** Says nothing about the allergens. */
    private long addDish(long category, String name) {
        return jdbc.queryForObject("""
                insert into dishes (category_id, name, description, price, meat, spiciness, serving_temperature, position)
                values (?, ?, 'A test dish', 8.50, 'MEAT_FREE', 'NOT_SPICY', 'WARM', 1) returning id""",
                Long.class, category, name);
    }

    /** A maximum of null means no limit. */
    private long addGroup(long dish, String name, Integer maxChoices, String defaultName) {
        return jdbc.queryForObject("""
                insert into option_groups (dish_id, name, max_choices, default_name, position)
                values (?, ?, ?, ?, 1) returning id""",
                Long.class, dish, name, maxChoices, defaultName);
    }

    /** Says nothing about the allergens. */
    private long addOption(long group, String name, String priceDifference) {
        return jdbc.queryForObject("""
                insert into dish_options (group_id, name, price_difference, added_meat, position)
                values (?, ?, ?, 'MEAT_FREE', 1) returning id""",
                Long.class, group, name, new BigDecimal(priceDifference));
    }

    /** As PostgreSQL writes a list, for example {MILK}. */
    private String allergens(String table, String column, long id) {
        return jdbc.queryForObject("select " + column + "::text from " + table + " where id = ?", String.class, id);
    }

    /** The name of the rule proves that the database refused the change for the right reason. */
    private static void assertRefused(String rule, Runnable change) {
        assertThatThrownBy(change::run)
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("\"" + rule + "\"");
    }
}
