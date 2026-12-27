package com.orderup.menu;

import java.math.BigDecimal;
import java.util.List;

/**
 * A dish as the menu describes it.
 *
 * @param ingredients the names of the ingredients in the recipe, without quantities
 * @param options     what the customer can change. A permitted substitution is an option too: "vegan cheese instead
 *                    of mozzarella" removes one ingredient and adds another
 */
// Still open in requirements.md: which attributes the assistant needs to answer preferences (warm, spicy, meat-free).
// Until we decide, it has only the description and the ingredients
public record Dish(long id, String category, String name, String description, BigDecimal price,
                   List<String> ingredients, AllergenInfo allergens, List<DishOption> options) {

    public Dish {
        ingredients = List.copyOf(ingredients);
        options = List.copyOf(options);
    }
}
