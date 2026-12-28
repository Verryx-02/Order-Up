package com.orderup.capacity;

import java.util.Map;
import java.util.Set;

/** How many portions the dish limits still allow. Used by availability to count the portions left. */
public interface DishLimits {

    /**
     * Returns how many portions of each dish the limits still allow, in the service period that customers can order
     * for now: the one in progress or, when the restaurant is closed, the next one.
     *
     * <p>Limits are optional: a dish without a limit is <b>not in the map</b>. Missing means "no limit", not zero.
     *
     * <p>The answer can be out of date a moment later: only {@link CapacityReservations#reserve} decides whether an
     * order fits.
     *
     * @return the portions left by dish ID: zero when nothing is left, also if the manager lowered the limit
     *         below what is already reserved
     */
    // One period at a time: ordering for a later one is the optional feature "scheduled preorders".
    // If we build it, this method needs the period as a parameter
    Map<Long, Integer> portionsLeft(Set<Long> dishIds);
}
