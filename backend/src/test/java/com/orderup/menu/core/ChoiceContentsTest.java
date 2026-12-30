package com.orderup.menu.core;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import com.orderup.menu.Allergen;
import com.orderup.menu.AllergenInfo;
import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import com.orderup.menu.Dish;
import com.orderup.menu.DishOption;
import com.orderup.menu.MeatContent;
import com.orderup.menu.OptionGroup;
import com.orderup.menu.ServingTemperature;
import com.orderup.menu.Spiciness;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.orderup.menu.Allergen.GLUTEN;
import static com.orderup.menu.Allergen.MILK;
import static com.orderup.menu.Allergen.SOYBEANS;
import static com.orderup.menu.MeatContent.MEAT_FREE;
import static org.assertj.core.api.Assertions.assertThat;

/** What a dish contains together with the chosen options. A wrong answer here can hurt a customer. */
@Tag("issue-35")
class ChoiceContentsTest {

    private static final long FIRST = 1;
    private static final long SECOND = 2;

    @Test
    void withoutOptionsTheAllergensAreTheOnesOfTheDish() {
        assertAllergens(contents(declared(GLUTEN, MILK), List.of(declared(SOYBEANS), new NotDeclared())),
                true, GLUTEN, MILK);
    }

    @Test
    void theChosenOptionsAddTheirAllergens() {
        List<AllergenInfo> added = List.of(declared(MILK, SOYBEANS), declared(GLUTEN));

        assertAllergens(contents(declared(MILK), added, FIRST), true, MILK, SOYBEANS);
        assertAllergens(contents(declared(MILK), added, FIRST, SECOND), true, GLUTEN, MILK, SOYBEANS);
    }

    @Test
    void noAllergensAtAllIsADeclaration() {
        assertAllergens(contents(declared(), List.of(declared()), FIRST), true);
    }

    @Test
    void ifTheDishDoesNotDeclareThemOnlyTheOnesOfTheOptionAreKnown() {
        assertAllergens(contents(new NotDeclared(), List.of(declared(SOYBEANS)), FIRST), false, SOYBEANS);
    }

    @Test
    void ifAnOptionDoesNotDeclareThemTheOthersAreStillKnown() {
        assertAllergens(contents(declared(MILK), List.of(new NotDeclared(), declared(GLUTEN)), FIRST, SECOND),
                false, GLUTEN, MILK);
    }

    @Test
    void ifNobodyDeclaresThemNoneIsKnown() {
        assertAllergens(contents(new NotDeclared(), List.of(new NotDeclared()), FIRST), false);
    }

    @ParameterizedTest
    @CsvSource({
            "MEAT_FREE,     MEAT_FREE,     MEAT_FREE",
            "MEAT_FREE,     CONTAINS_MEAT, CONTAINS_MEAT",
            "MEAT_FREE,     NOT_DECLARED,  NOT_DECLARED",
            "CONTAINS_MEAT, MEAT_FREE,     CONTAINS_MEAT",
            "CONTAINS_MEAT, NOT_DECLARED,  CONTAINS_MEAT",
            "NOT_DECLARED,  MEAT_FREE,     NOT_DECLARED",
            "NOT_DECLARED,  CONTAINS_MEAT, CONTAINS_MEAT"})
    void theMeatIsTheOneOfTheDishAndOfTheChosenOption(MeatContent ofTheDish, MeatContent added, MeatContent expected) {
        Dish dish = dish(declared(), ofTheDish, List.of(option(FIRST, declared(), added)));

        assertThat(ChoiceContents.of(dish, Set.of(FIRST)).meat()).isEqualTo(expected);
        assertThat(ChoiceContents.of(dish, Set.of()).meat()).isEqualTo(ofTheDish);
    }

    private static void assertAllergens(ChoiceContents contents, boolean declared, Allergen... known) {
        assertThat(contents.allergensDeclared()).isEqualTo(declared);
        assertThat(contents.knownAllergens()).containsExactlyInAnyOrder(known);
    }

    /** The options of the dish are FIRST and SECOND, in the order of what they add. */
    private static ChoiceContents contents(AllergenInfo ofTheDish, List<AllergenInfo> added, Long... chosen) {
        List<DishOption> options = IntStream.range(0, added.size())
                .mapToObj(i -> option(i + 1, added.get(i), MEAT_FREE)).toList();
        return ChoiceContents.of(dish(ofTheDish, MEAT_FREE, options), Set.of(chosen));
    }

    private static Declared declared(Allergen... allergens) {
        return new Declared(Set.of(allergens));
    }

    private static DishOption option(long id, AllergenInfo added, MeatContent meat) {
        return new DishOption(id, "Option " + id, BigDecimal.ZERO, added, meat);
    }

    private static Dish dish(AllergenInfo allergens, MeatContent meat, List<DishOption> options) {
        // One group for each option: the choice reads all the groups
        List<OptionGroup> groups = options.stream()
                .map(option -> new OptionGroup(option.id(), "Group " + option.id(), 1, null, List.of(option)))
                .toList();
        return new Dish(1, "Category", "Dish", "A test dish", BigDecimal.TEN, List.of(), allergens, meat,
                Spiciness.NOT_SPICY, ServingTemperature.WARM, groups);
    }
}
