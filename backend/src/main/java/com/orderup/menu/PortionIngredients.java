package com.orderup.menu;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The answer to {@link DishPreparation#ingredientsPerPortion}. Each requested choice is in one of the two fields, never
 * in both.
 *
 * @param byChoice   for each allowed choice, the quantity of each ingredient by ingredient ID, in the unit that
 *                   inventory defines for it. There is always at least one ingredient, and every quantity is positive:
 *                   an ingredient that an option removes is not in the map
 * @param notAllowed the choices that menu does not allow, for example because the manager has just removed the dish. To
 *                   know why, ask {@link DishChoiceChecker#check}
 */
// Not a sealed result like ChoiceResult: some choices can be allowed and others not, in the same answer
public record PortionIngredients(Map<DishChoice, Map<Long, BigDecimal>> byChoice, Set<DishChoice> notAllowed) {

    public PortionIngredients {
        // Map.copyOf alone would copy only the outer map: the quantities inside could still change
        byChoice = byChoice.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> Map.copyOf(entry.getValue())));
        notAllowed = Set.copyOf(notAllowed);
    }
}
