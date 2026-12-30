package com.orderup.menu.adapters;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.orderup.TestcontainersConfiguration;
import com.orderup.menu.MenuRows;
import com.orderup.menu.core.DishIngredients;
import com.orderup.menu.core.DishRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/** Until #40 the ingredients come from a list in the code. Every test is undone at its end. */
@Tag("issue-35")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class SampleDishIngredientsTest {

    private static final List<String> OF_THE_SORBET = List.of("lemons", "sugar", "water");

    @Autowired
    DishIngredients ingredients;

    @Autowired
    DishRepository dishes;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void aDishIsFoundByItsNameAndAnUnknownOneHasAnEmptyList() {
        MenuRows rows = new MenuRows(jdbc);
        long category = rows.addCategory(1, "Desserts");
        long sorbet = rows.addDish(category, 1, "Lemon sorbet", "3.90", "{}");
        long unknown = rows.addDish(category, 2, "Another dessert", "3.90", "{}");

        assertThat(ingredients.namesOf(Set.of(sorbet, unknown)))
                .isEqualTo(Map.of(sorbet, OF_THE_SORBET, unknown, List.of()));
    }

    /** The manager can delete a dish while the menu page is reading it: the page must not fail. */
    @Test
    void aDishThatWasJustDeletedHasAnEmptyList() {
        assertThat(ingredients.namesOf(Set.of(1L))).isEqualTo(Map.of(1L, List.of()));
    }

    @Test
    void theDishIsReadWithItsIngredients() {
        MenuRows rows = new MenuRows(jdbc);
        long sorbet = rows.addDish(rows.addCategory(1, "Desserts"), 1, "Lemon sorbet", "3.90", "{}");

        assertThat(dishes.findById(sorbet).orElseThrow().ingredients()).isEqualTo(OF_THE_SORBET);
    }
}
