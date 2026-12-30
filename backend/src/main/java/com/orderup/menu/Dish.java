package com.orderup.menu;

import java.math.BigDecimal;
import java.util.List;

/**
 * A dish as the menu describes it.
 *
 * @param price        the price of one portion without options
 * @param ingredients  the names of the ingredients in the recipe, without quantities
 * @param allergens    the allergens of the dish without options: each option declares what it adds
 * @param meat         whether the dish without options contains meat: each option declares what it adds
 * @param spiciness    how spicy the dish is without options
 * @param temperature  how the dish is served
 * @param optionGroups what the customer can change, in the order of the menu. A permitted substitution is an option
 *                     too: "vegan cheese instead of mozzarella" removes one ingredient and adds another
 */
// The assistant answers preferences such as "warm, not too spicy, with no meat" with these attributes. It never
// deduces them from the name or from the ingredients (ADR 0006)
public record Dish(long id, String category, String name, String description, BigDecimal price,
                   List<String> ingredients, AllergenInfo allergens, MeatContent meat, Spiciness spiciness,
                   ServingTemperature temperature, List<OptionGroup> optionGroups) {

    public Dish {
        ingredients = List.copyOf(ingredients);
        optionGroups = List.copyOf(optionGroups);
    }
}
