package com.orderup.menu;

import java.math.BigDecimal;

import org.springframework.jdbc.core.JdbcTemplate;

/** Writes a menu in the tables, for the tests. The allergens are as PostgreSQL writes a list, for example {MILK}. */
public record MenuRows(JdbcTemplate jdbc) {

    public long addCategory(int position, String name) {
        return jdbc.queryForObject("insert into categories (position, name) values (?, ?) returning id",
                Long.class, position, name);
    }

    public long addDish(long category, int position, String name, String price, String allergens) {
        return jdbc.queryForObject("""
                insert into dishes (category_id, position, name, price, allergens, description,
                                    meat, spiciness, serving_temperature)
                values (?, ?, ?, ?, ?::text[], 'A test dish', 'MEAT_FREE', 'MILD', 'COLD') returning id""",
                Long.class, category, position, name, new BigDecimal(price), allergens);
    }

    /** A maximum of null means no limit. */
    public long addGroup(long dish, int position, String name, Integer maxChoices, String defaultName) {
        return jdbc.queryForObject("""
                insert into option_groups (dish_id, position, name, max_choices, default_name)
                values (?, ?, ?, ?, ?) returning id""",
                Long.class, dish, position, name, maxChoices, defaultName);
    }

    public long addOption(long group, int position, String name, String priceDifference, String addedAllergens) {
        return jdbc.queryForObject("""
                insert into dish_options (group_id, position, name, price_difference, added_allergens, added_meat)
                values (?, ?, ?, ?, ?::text[], 'CONTAINS_MEAT') returning id""",
                Long.class, group, position, name, new BigDecimal(priceDifference), addedAllergens);
    }
}
