package com.orderup.menu.core;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.ChoiceProblem;
import com.orderup.menu.ChoiceProblem.DishNotOnMenu;
import com.orderup.menu.ChoiceProblem.OptionNotOffered;
import com.orderup.menu.ChoiceProblem.OptionsNotCompatible;
import com.orderup.menu.ChoiceResult;
import com.orderup.menu.ChoiceResult.Invalid;
import com.orderup.menu.ChoiceResult.Valid;
import com.orderup.menu.Dish;
import com.orderup.menu.DishChoice;
import com.orderup.menu.DishOption;
import com.orderup.menu.MeatContent;
import com.orderup.menu.OptionGroup;
import com.orderup.menu.PricedDish;
import com.orderup.menu.PricedOption;
import com.orderup.menu.ServingTemperature;
import com.orderup.menu.Spiciness;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Which choices are allowed and what they cost. No Spring and no database: the menu is a list. */
@Tag("issue-35")
class MenuChoiceCheckerTest {

    // The IDs are not in the order of the menu on purpose
    private static final DishOption LARGE = option(19, "Large", "2.50");
    private static final DishOption SMALL = option(11, "Small", "-1.50");
    private static final DishOption OLIVES = option(17, "Olives", "0.80");
    private static final DishOption MUSHROOMS = option(12, "Mushrooms", "1.00");
    private static final DishOption HAM = option(13, "Ham", "1.80");
    private static final DishOption NO_BASIL = option(18, "No basil", "0.00");
    private static final DishOption NO_TOMATO = option(14, "No tomato", "0.00");
    private static final DishOption BIG_BOTTLE = option(21, "Big bottle", "1.00");

    private static final Dish MARGHERITA = dish(1, "Margherita", "8.50",
            new OptionGroup(1, "Size", 1, "Regular", List.of(LARGE, SMALL)),
            new OptionGroup(2, "Extras", 2, null, List.of(OLIVES, MUSHROOMS, HAM)),
            new OptionGroup(3, "Without", null, null, List.of(NO_BASIL, NO_TOMATO)));
    private static final Dish WATER = dish(2, "Water", "1.80",
            new OptionGroup(4, "Size", 1, "Regular", List.of(BIG_BOTTLE)));

    private final MenuChoiceChecker checker = new MenuChoiceChecker(new MenuInMemory(List.of(MARGHERITA, WATER)));

    @Test
    void aDishCanBeOrderedAsItIs() {
        assertThat(check()).isEqualTo(new Valid(new PricedDish(1, "Margherita", new BigDecimal("8.50"), List.of())));
    }

    @Test
    void anOptionChangesThePrice() {
        assertThat(priceOf(LARGE)).isEqualTo("11.00");
        assertThat(priceOf(SMALL)).isEqualTo("7.00");
        assertThat(priceOf(NO_BASIL)).isEqualTo("8.50");
    }

    @Test
    void theOptionsAreInTheOrderOfTheMenu() {
        assertThat(check(HAM, SMALL, OLIVES)).isEqualTo(new Valid(new PricedDish(1, "Margherita",
                new BigDecimal("8.50"), List.of(priced(SMALL), priced(OLIVES), priced(HAM)))));
        assertThat(priceOf(HAM, SMALL, OLIVES)).isEqualTo("9.60");
    }

    @Test
    void aGroupAcceptsAsManyOptionsAsItsMaximum() {
        assertThat(check(OLIVES, HAM)).isInstanceOf(Valid.class);
    }

    @Test
    void aGroupRefusesMoreOptionsThanItsMaximum() {
        assertThat(problemsOf(check(LARGE, SMALL))).containsExactly(new OptionsNotCompatible(Set.of(19L, 11L)));
        assertThat(problemsOf(check(OLIVES, MUSHROOMS, HAM)))
                .containsExactly(new OptionsNotCompatible(Set.of(17L, 12L, 13L)));
    }

    @Test
    void aGroupWithoutMaximumAcceptsAllItsOptions() {
        assertThat(check(NO_BASIL, NO_TOMATO)).isInstanceOf(Valid.class);
    }

    @Test
    void anOptionOfAnotherDishIsNotOffered() {
        assertThat(problemsOf(check(BIG_BOTTLE))).containsExactly(new OptionNotOffered(21));
    }

    @Test
    void anOptionThatDoesNotExistIsNotOffered() {
        ChoiceResult result = checker.check(new DishChoice(1, Set.of(99L)));

        assertThat(problemsOf(result)).containsExactly(new OptionNotOffered(99));
    }

    @Test
    void allTheProblemsAreReportedTogether() {
        ChoiceResult result = checker.check(new DishChoice(1, Set.of(99L, 21L, 19L, 11L, 17L, 12L, 13L, 18L)));

        assertThat(problemsOf(result)).containsExactly(
                new OptionNotOffered(21),
                new OptionNotOffered(99),
                new OptionsNotCompatible(Set.of(19L, 11L)),
                new OptionsNotCompatible(Set.of(17L, 12L, 13L)));
    }

    @Test
    void aDishThatDoesNotExistIsNotOnTheMenu() {
        ChoiceResult result = checker.check(new DishChoice(7, Set.of(19L)));

        assertThat(problemsOf(result)).containsExactly(new DishNotOnMenu(7));
    }

    private ChoiceResult check(DishOption... options) {
        Set<Long> ids = Set.copyOf(Arrays.stream(options).map(DishOption::id).toList());
        return checker.check(new DishChoice(1, ids));
    }

    private String priceOf(DishOption... options) {
        assertThat(check(options)).isInstanceOf(Valid.class);
        return ((Valid) check(options)).dish().price().toString();
    }

    private static List<ChoiceProblem> problemsOf(ChoiceResult result) {
        assertThat(result).isInstanceOf(Invalid.class);
        return ((Invalid) result).problems();
    }

    private static PricedOption priced(DishOption option) {
        return new PricedOption(option.id(), option.name(), option.priceDifference());
    }

    private static DishOption option(long id, String name, String priceDifference) {
        return new DishOption(id, name, new BigDecimal(priceDifference), new Declared(Set.of()), MeatContent.MEAT_FREE);
    }

    private static Dish dish(long id, String name, String price, OptionGroup... groups) {
        return new Dish(id, "Category", name, "A test dish", new BigDecimal(price), List.of(), new Declared(Set.of()),
                MeatContent.MEAT_FREE, Spiciness.NOT_SPICY, ServingTemperature.WARM, List.of(groups));
    }

    private record MenuInMemory(List<Dish> findAll) implements DishRepository {

        @Override
        public Optional<Dish> findById(long dishId) {
            return findAll.stream().filter(dish -> dish.id() == dishId).findFirst();
        }
    }
}
