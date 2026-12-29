package com.orderup.availability;

import java.util.Map;

import com.orderup.menu.DishChoice;

/**
 * Reserves everything an order needs: ingredients, portions of the dish limits and a place in the slot. Used by
 * ordering.
 *
 * <p>What each step does:
 *
 * <pre>
 *            ingredients          place and portions
 *            (inventory)          (capacity)
 * reserve    sets them aside      takes a place and the portions
 * consume    uses them            nothing: they simply stay taken
 * release    frees them           frees the place and the portions
 * </pre>
 *
 * <p>Every method runs inside the transaction of the caller, so that stock, capacity and order change together
 * or not at all (ADR 0008).
 */
// Always call inventory first and capacity second. With a different order, two transactions could wait for each other
// forever (ADR 0004)
public interface OrderReservationService {

    /**
     * Reserves everything the order needs, or nothing if even one thing does not fit.
     *
     * @param orderId  the order must already have its ID, so ordering saves it first, in the same transaction
     * @param portions how many portions of each choice the whole order has
     * @throws IllegalArgumentException if there are no portions or a number is not positive
     * @throws IllegalStateException    if the order already has a reservation
     */
    // Menu, inventory and capacity answer separately, and a "no" is a result, which does not undo the transaction. So:
    // 1. ask menu for the ingredients of each choice. Each choice that menu does not allow is a problem;
    // 2. ask menu which dishes are marked as unavailable. Each one is a problem;
    // 3. ask both inventory and capacity for the choices that menu allows, even if there is already a problem: the
    //    customer sees every problem at once. If menu allows none, skip this step: both refuse an empty request;
    // 4. if there is any problem, call release on whichever said yes. That can be both, when the only problem comes
    //    from menu. Otherwise they would hold ingredients or a place for an order that was refused
    AvailabilityResult reserve(long orderId, long slotId, Map<DishChoice, Integer> portions);

    /**
     * Uses the reserved ingredients, because the kitchen starts to prepare the order. From now on the reservation is
     * final.
     *
     * <p>Calling it again for the same order changes nothing.
     *
     * @throws IllegalStateException if the order has no reservation, or it was released
     */
    void consume(long orderId);

    /**
     * Frees everything the order reserved, because the order will not be prepared.
     *
     * <p>The order was cancelled, rejected or expired <b>before preparation</b>. After a
     * {@link AvailabilityResult.NotReserved} there is nothing to release.
     *
     * <p>For the caller: do not call it once preparation has started. Capacity would give the place to another
     * customer, although the kitchen has already worked on this order. Neither availability nor capacity can check
     * this: only ordering knows the state of the order.
     *
     * <p>Calling it again, or for an order that has no reservation, changes nothing.
     */
    void release(long orderId);
}
