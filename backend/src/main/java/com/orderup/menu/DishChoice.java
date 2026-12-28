package com.orderup.menu;

import java.util.Set;

/**
 * A dish with the options that a customer chose. "Margherita, large, extra mozzarella" is dish 1 with options 11
 * and 12.
 *
 * <p>It has only IDs, because only menu knows what an option means, what it costs and which ingredients it changes.
 *
 * <p><b>Our choice: every dish has a default</b>, which customers can order without choosing anything. A margherita has
 * the normal size, and "large" is an option like "extra mozzarella". So a dish without options is always allowed, and
 * the menu page can ask how many portions of it are left.
 *
 * <p><b>Our choice: each option at most once</b>, which is why this is a set. For a "double extra mozzarella" the
 * manager adds another option.
 *
 * @param optionIds empty for the default dish
 */
// Options are rows in the database and not an enum, because the manager changes them while the application runs.
// Each option belongs to one dish: "large" costs and weighs something different for a pizza and for a tiramisu
public record DishChoice(long dishId, Set<Long> optionIds) {

    public DishChoice {
        optionIds = Set.copyOf(optionIds);
    }
}
