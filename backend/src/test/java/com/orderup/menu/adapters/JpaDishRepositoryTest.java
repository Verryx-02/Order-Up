package com.orderup.menu.adapters;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import com.orderup.TestcontainersConfiguration;
import com.orderup.menu.Allergen;
import com.orderup.menu.AllergenInfo;
import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import com.orderup.menu.Dish;
import com.orderup.menu.DishOption;
import com.orderup.menu.MeatContent;
import com.orderup.menu.MenuRows;
import com.orderup.menu.OptionGroup;
import com.orderup.menu.ServingTemperature;
import com.orderup.menu.Spiciness;
import com.orderup.menu.core.DishRepository;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/** Reads the menu from a real database. Every test is undone at its end. */
@Tag("issue-35")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class JpaDishRepositoryTest {

    @Autowired
    DishRepository dishes;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    EntityManager entityManager;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    private MenuRows rows;

    @BeforeEach
    void startWithAnEmptyMenu() {
        rows = new MenuRows(jdbc);
    }

    @Test
    void aDishIsReadWithItsGroupsAndOptions() {
        long id = rows.addDish(rows.addCategory(1, "Pizza"), 1, "Test pizza", "8.50", "{MILK,GLUTEN}");
        long cheese = rows.addGroup(id, 1, "Cheese", 1, "Mozzarella");
        long vegan = rows.addOption(cheese, 1, "Vegan cheese", "1.50", "{SOYBEANS}");
        long extras = rows.addGroup(id, 2, "Extras", null, null);
        long ham = rows.addOption(extras, 1, "Ham", "2.00", null);

        Dish expected = new Dish(id, "Pizza", "Test pizza", "A test dish", new BigDecimal("8.50"), List.of(),
                new Declared(Set.of(Allergen.GLUTEN, Allergen.MILK)), MeatContent.MEAT_FREE, Spiciness.MILD,
                ServingTemperature.COLD, List.of(
                        new OptionGroup(cheese, "Cheese", 1, "Mozzarella", List.of(
                                new DishOption(vegan, "Vegan cheese", new BigDecimal("1.50"),
                                        new Declared(Set.of(Allergen.SOYBEANS)), MeatContent.CONTAINS_MEAT))),
                        new OptionGroup(extras, "Extras", null, null, List.of(
                                new DishOption(ham, "Ham", new BigDecimal("2.00"),
                                        new NotDeclared(), MeatContent.CONTAINS_MEAT)))));
        assertThat(dishes.findById(id)).contains(expected);
        assertThat(dishes.findAll()).containsExactly(expected);
    }

    /** Confusing the two can hurt someone with an allergy. */
    @Test
    void notDeclaredIsNeverReadAsNoAllergens() {
        long category = rows.addCategory(1, "Pizza");
        long unknown = rows.addDish(category, 1, "Unknown", "8.50", null);
        long none = rows.addDish(category, 2, "None", "8.50", "{}");
        long group = rows.addGroup(none, 1, "Extras", null, null);
        rows.addOption(group, 1, "Unknown", "1.00", null);
        rows.addOption(group, 2, "None", "1.00", "{}");

        AllergenInfo notDeclared = new NotDeclared();
        AllergenInfo noAllergens = new Declared(Set.of());
        assertThat(dishes.findById(unknown).orElseThrow().allergens()).isEqualTo(notDeclared);
        Dish dish = dishes.findById(none).orElseThrow();
        assertThat(dish.allergens()).isEqualTo(noAllergens);
        assertThat(dish.optionGroups().getFirst().options()).extracting(DishOption::addedAllergens)
                .containsExactly(notDeclared, noAllergens);
    }

    @Test
    void everythingIsInTheOrderOfThePositionsAndThenOfTheIds() {
        long desserts = rows.addCategory(2, "Desserts");
        long drinks = rows.addCategory(2, "Drinks");
        long pizza = rows.addCategory(1, "Pizza");
        rows.addDish(drinks, 1, "Water", "1.80", "{}");
        rows.addDish(desserts, 1, "Tiramisu", "4.20", "{}");
        rows.addDish(pizza, 2, "Diavola", "10.00", "{}");
        rows.addDish(pizza, 2, "Bufala", "10.50", "{}");
        long margherita = rows.addDish(pizza, 1, "Margherita", "8.50", "{}");
        long without = rows.addGroup(margherita, 2, "Without", null, null);
        rows.addGroup(margherita, 2, "Extras", null, null);
        rows.addGroup(margherita, 1, "Size", 1, null);
        rows.addOption(without, 2, "No tomato", "0.00", "{}");
        rows.addOption(without, 2, "No basil", "0.00", "{}");
        rows.addOption(without, 1, "No oil", "0.00", "{}");

        List<Dish> menu = dishes.findAll();

        assertThat(menu).extracting(Dish::name)
                .containsExactly("Margherita", "Diavola", "Bufala", "Tiramisu", "Water");
        assertThat(menu.getFirst()).isEqualTo(dishes.findById(margherita).orElseThrow());
        List<OptionGroup> groups = menu.getFirst().optionGroups();
        assertThat(groups).extracting(OptionGroup::name).containsExactly("Size", "Without", "Extras");
        assertThat(groups.get(1).options()).extracting(DishOption::name)
                .containsExactly("No oil", "No tomato", "No basil");
    }

    @Test
    void aDishThatIsNotOnTheMenuIsNotFound() {
        long id = rows.addDish(rows.addCategory(1, "Pizza"), 1, "Test pizza", "8.50", "{}");
        assertThat(dishes.findById(id)).isPresent();
        assertThat(dishes.findById(id + 1)).isEmpty();
    }

    @Test
    void aLongerMenuNeedsNoMoreQueries() {
        addDishesWithOptions("Short", 1);
        long queriesForOneDish = countQueriesOfTheMenu(1);

        addDishesWithOptions("Long", 20);

        assertThat(countQueriesOfTheMenu(21)).isEqualTo(queriesForOneDish);
    }

    private void addDishesWithOptions(String category, int number) {
        long categoryId = rows.addCategory(1, category);
        for (int i = 1; i <= number; i++) {
            long dish = rows.addDish(categoryId, i, category + " " + i, "8.50", "{}");
            rows.addOption(rows.addGroup(dish, 1, "Size", 1, null), 1, "Large", "2.00", "{}");
            rows.addOption(rows.addGroup(dish, 2, "Extras", 1, null), 1, "Ham", "2.00", "{}");
        }
    }

    private long countQueriesOfTheMenu(int expectedDishes) {
        entityManager.clear(); // otherwise Hibernate would remember the dishes of the last time
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        try {
            statistics.clear();
            assertThat(dishes.findAll()).hasSize(expectedDishes);
            return statistics.getPrepareStatementCount();
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }
}
