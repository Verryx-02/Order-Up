package com.orderup.menu;

import java.util.Set;

/** What the kitchen needs to prepare the dishes. Used by availability to count the portions and to reserve. */
public interface DishPreparation {

    /**
     * Returns the ingredients of one portion of each choice: the recipe of the dish plus the changes of its options.
     *
     * <p>A choice that is not allowed does not cause an error: the answer lists it separately, next to the ingredients
     * of the others. So one removed dish does not block the whole menu page, and at checkout the customer sees every
     * problem at once.
     */
    // At least one ingredient: a dish without a recipe must not be on the menu. Nobody could count its portions, and
    // inventory rejects a reservation without quantities.
    // Many choices in one call, because the menu page needs all the dishes together
    PortionIngredients ingredientsPerPortion(Set<DishChoice> choices);

    /**
     * Returns which of these dishes the staff marked as unavailable. Nobody can order them, even if there are
     * enough ingredients.
     */
    Set<Long> markedUnavailable(Set<Long> dishIds);
}
