package com.orderup.menu;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

/** What the kitchen needs to prepare the dishes. Used by availability to count the portions and to reserve. */
public interface DishPreparation {

    /**
     * Returns the ingredients of one portion of each choice: the recipe of the dish plus the changes of its options.
     *
     * @return for each choice, the quantity of each ingredient by ingredient ID, in the unit that inventory defines
     *         for it. Always positive: an ingredient that an option removes is not in the map.
     *         There is always at least one ingredient
     * @throws IllegalArgumentException if a choice is not allowed: the caller checks it first with
     *                                  {@link DishChoiceChecker#check}
     */
    // At least one ingredient: a dish without a recipe must not be on the menu. Nobody could count its portions, and
    // inventory rejects a reservation without quantities.
    // Many choices in one call, because the menu page needs all the dishes together
    Map<DishChoice, Map<Long, BigDecimal>> ingredientsPerPortion(Set<DishChoice> choices);

    /**
     * Returns which of these dishes the staff marked as unavailable. Nobody can order them, even if there are
     * enough ingredients.
     */
    Set<Long> markedUnavailable(Set<Long> dishIds);
}
