package com.orderup.availability;

import com.orderup.menu.DishChoice;

/**
 * Why an order does not fit, in words that a customer understands: dishes and slots, never ingredients. All of these
 * are normal during a rush, so they are results and not exceptions.
 *
 * <p>Sealed: a switch must handle every case to compile.
 */
public sealed interface AvailabilityProblem {

    /**
     * Menu does not allow the choice, for example because the manager removed the dish while it was in the cart. The
     * customer must take it out of the cart or change its options.
     */
    record ChoiceNotAllowed(DishChoice choice) implements AvailabilityProblem {
    }

    /** The staff marked the dish as unavailable. */
    record DishUnavailable(long dishId) implements AvailabilityProblem {
    }

    /**
     * There are fewer portions than requested, because of the ingredients or of the dish limit.
     *
     * @param left how many portions fit <b>if the rest of the order stays the same</b>. Two dishes that share a scarce
     *             ingredient are both reported, but reducing one of them can be enough. Zero if the rest of the order
     *             already needs too much
     */
    record NotEnoughPortions(DishChoice choice, int requested, int left) implements AvailabilityProblem {
    }

    /** The slot does not exist, was removed or cannot be chosen yet: the customer must choose another one. */
    record SlotNotOffered(long slotId) implements AvailabilityProblem {
    }

    /** Other orders took all the places: the customer must choose another slot. */
    record SlotFull(long slotId) implements AvailabilityProblem {
    }

    /** The slot does not take orders any more, because its start is too close: the customer must choose another one. */
    record SlotClosed(long slotId) implements AvailabilityProblem {
    }
}
