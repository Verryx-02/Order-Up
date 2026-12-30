package com.orderup.menu;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that a dish on the menu never changes after it is created. */
class DishTest {

    /**
     * The dish keeps its own copy of the ingredients and of the option groups: emptying the lists that created it must
     * not empty the dish.
     */
    @Test
    void theDishDoesNotChangeWithTheOriginalLists() {
        var extraHam = new DishOption(14, "Extra ham", new BigDecimal("2.00"),
                new AllergenInfo.NotDeclared(), MeatContent.CONTAINS_MEAT);
        var ingredients = new ArrayList<>(List.of("Dough", "Mozzarella"));
        var extras = new OptionGroup(3, "Extras", null, null, List.of(extraHam));
        var optionGroups = new ArrayList<>(List.of(extras));
        var margherita = new Dish(1, "Pizza", "Margherita", "Tomato and mozzarella", new BigDecimal("8.00"),
                ingredients, new AllergenInfo.Declared(Set.of(Allergen.GLUTEN, Allergen.MILK)),
                MeatContent.MEAT_FREE, Spiciness.NOT_SPICY, ServingTemperature.WARM, optionGroups);

        ingredients.clear();
        optionGroups.clear();

        assertThat(margherita.ingredients()).containsExactly("Dough", "Mozzarella");
        assertThat(margherita.optionGroups()).containsExactly(extras);
    }

    /** The group keeps its own copy too: a customer never sees a group that loses its options. */
    @Test
    void theGroupDoesNotChangeWithTheOriginalList() {
        var large = new DishOption(11, "Large", new BigDecimal("3.00"),
                new AllergenInfo.Declared(Set.of()), MeatContent.MEAT_FREE);
        var options = new ArrayList<>(List.of(large));
        var size = new OptionGroup(1, "Size", 1, "Regular", options);

        options.clear();

        assertThat(size.options()).containsExactly(large);
    }
}
