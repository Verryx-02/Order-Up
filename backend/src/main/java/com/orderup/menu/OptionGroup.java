package com.orderup.menu;

import java.util.List;

/**
 * Options of a dish that belong together, for example "Size" or "Extras". The customer can always leave a group as
 * it is.
 *
 * @param maxChoices  how many options of this group the customer can choose together. Null: no limit
 * @param defaultName what the customer gets without choosing, for example "Fior di latte" in the group "Cheese". An
 *                    option of this group takes its place, so it is a substitution: "vegan cheese" replaces the fior
 *                    di latte. Null: the options only add something or take something away. Only a group with a
 *                    maximum of 1 can have a default
 * @param options     in the order of the menu
 */
public record OptionGroup(long id, String name, Integer maxChoices, String defaultName, List<DishOption> options) {

    public OptionGroup {
        options = List.copyOf(options);
    }
}
