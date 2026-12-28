package com.orderup.menu;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DishTest {

    @Test
    void theDishDoesNotChangeWithTheOriginalLists() {
        var extraHam = new DishOption(14, "Extra ham", new BigDecimal("2.00"),
                new AllergenInfo.NotDeclared(), MeatContent.CONTAINS_MEAT);
        var ingredients = new ArrayList<>(List.of("Dough", "Mozzarella"));
        var options = new ArrayList<>(List.of(extraHam));
        var margherita = new Dish(1, "Pizza", "Margherita", "Tomato and mozzarella", new BigDecimal("8.00"),
                ingredients, new AllergenInfo.Declared(Set.of(Allergen.GLUTEN, Allergen.MILK)),
                MeatContent.MEAT_FREE, Spiciness.NOT_SPICY, ServingTemperature.WARM, options);

        ingredients.clear();
        options.clear();

        assertThat(margherita.ingredients()).containsExactly("Dough", "Mozzarella");
        assertThat(margherita.options()).containsExactly(extraHam);
    }
}
