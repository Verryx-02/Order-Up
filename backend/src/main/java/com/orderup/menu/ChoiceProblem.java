package com.orderup.menu;

import java.util.Set;

/**
 * Why a choice is not allowed. The manager can change the menu while a dish is in the cart, so all of these are
 * results and not exceptions.
 *
 * <p>Sealed: a switch must handle every case to compile.
 */
public sealed interface ChoiceProblem {

    /** The dish does not exist, or it is no longer on the menu. */
    record DishNotOnMenu(long dishId) implements ChoiceProblem {
    }

    /** The option does not exist, belongs to another dish or is no longer offered. */
    record OptionNotOffered(long optionId) implements ChoiceProblem {
    }

    /** These options cannot go together, for example two sizes. */
    record OptionsNotCompatible(Set<Long> optionIds) implements ChoiceProblem {

        public OptionsNotCompatible {
            optionIds = Set.copyOf(optionIds);
        }
    }

    /**
     * The customer must still choose something, for example the size.
     *
     * @param what the name to show to the customer
     */
    record ChoiceMissing(String what) implements ChoiceProblem {
    }
}
