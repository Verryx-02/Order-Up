package com.orderup.capacity;

import java.util.Map;

/**
 * Reserves a place in a collection slot, and portions of the dishes that have a limit. Used by availability.
 *
 * <p><b>Our choice: once the kitchen starts to prepare an order, its reservation is final.</b> Even if the order is
 * cancelled later, its place and portions stay taken, because the kitchen has already worked on it. We chose the
 * simplest rule on purpose and can change it later, for example to give the place back when there is still time to
 * cook another order.
 *
 * <p>For this reason there is no consume, unlike in inventory: when preparation starts, nothing changes here.
 *
 * <p>Two rules say which slots customers can choose:
 * <ul>
 * <li><b>One service period at a time.</b> Each period opens as soon as the last slot of the previous one closes. For
 *     example, if the last slot of lunch closes at 14:25, customers can order for dinner from 14:25 on, even if lunch
 *     ends at 15:00. Ordering further ahead is the optional feature "scheduled preorders". {@link DishLimits} follows
 *     the same rule.
 * <li><b>A slot closes some minutes before it starts</b>, to leave the kitchen the time to cook. The manager chooses
 *     how many: with 20 minutes, nobody can choose the slot of 12:30 from 12:10 on.
 * </ul>
 *
 * <p>The order ID is only a label on the reservation: capacity knows nothing else about the order.
 *
 * <p>Every method runs inside the transaction of the caller, so that stock, capacity and order change together
 * or not at all (ADR 0008).
 */
// Every method locks the slot first, then the dish limits in order of dish ID. The caller always calls inventory
// before capacity. With a different order, two transactions could wait for each other forever (ADR 0004)
public interface CapacityReservations {

    /**
     * Reserves one place in the slot and all the portions, or nothing if even one of them does not fit.
     *
     * <p>An order takes one place, however many dishes it has. The limits are those of the service period of the
     * slot.
     *
     * @param orderId  the order must already have its ID, so ordering saves it first, in the same transaction
     * @param portions how many portions of each dish the whole order has, by dish ID. Pass every dish: the caller
     *                 does not need to know which ones have a limit. The same dish with different options counts
     *                 as one dish, so the caller adds the portions together
     * @throws IllegalArgumentException if there are no portions or a number is not positive
     * @throws IllegalStateException    if the order already has a reservation
     */
    // The implementation stores the portions of every dish, also without a limit: if the manager adds a limit
    // during the service, the portions already ordered must count
    CapacityResult reserve(long orderId, long slotId, Map<Long, Integer> portions);

    /**
     * Frees the place and the portions, because the order will not be prepared.
     *
     * <p>The order was cancelled, rejected or expired <b>before preparation</b>, or something else that it needs
     * could not be reserved.
     *
     * <p>For the caller: do not call it once preparation has started, because the reservation is final (see above).
     * Capacity cannot check this, because nobody tells it when preparation starts. Inventory can, because of its
     * consume.
     *
     * <p>Calling it again, or for an order that has no reservation, changes nothing.
     */
    void release(long orderId);
}
