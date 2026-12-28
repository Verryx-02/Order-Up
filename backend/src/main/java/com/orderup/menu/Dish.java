package com.orderup.menu;

import java.math.BigDecimal;
import java.util.List;

/**
 * A dish as the menu describes it.
 *
 * @param price       the price of one portion without options
 * @param ingredients the names of the ingredients in the recipe, without quantities
 * @param allergens   the allergens of the dish without options: each option declares what it adds
 * @param options     what the customer can change. A permitted substitution is an option too: "vegan cheese instead
 *                    of mozzarella" removes one ingredient and adds another
 */
// Still missing: the attributes that the assistant needs to answer preferences, which are meat-free, spiciness and
// serving temperature (ADR 0006)
public record Dish(long id, String category, String name, String description, BigDecimal price,
                   List<String> ingredients, AllergenInfo allergens, List<DishOption> options) {

    public Dish {
        ingredients = List.copyOf(ingredients);
        options = List.copyOf(options);
    }
}
