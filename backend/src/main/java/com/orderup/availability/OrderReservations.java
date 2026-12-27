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
 *            inventory            capacity
 * reserve    sets food aside      takes a place and the portions
 * consume    the food is used     nothing: they simply stay taken
 * release    frees the food       frees the place and the portions
 * </pre>
 *
 * <p>Every method runs inside the transaction of the caller, so that stock, capacity and order change together
 * or not at all (ADR 0008).
 */
// Every method calls inventory first and capacity second. With a different order, two checkouts could wait for each
// other forever (ADR 0004)
public interface OrderReservations {

    /**
     * Reserves everything the order needs, or nothing if even one thing does not fit.
     *
     * @param orderId  the order must already have its ID, so ordering saves it first, in the same transaction
     * @param portions how many portions of each choice the whole order has
     * @throws IllegalArgumentException if there are no portions, a number is not positive or menu does not allow a
     *                                  choice: the caller checks the choices first with menu
     * @throws IllegalStateException    if the order already has a reservation
     */
    // Inventory and capacity answer separately, and a "no" is a result, which does not undo the transaction. So:
    // 1. ask both, even if inventory already said no: the customer sees every problem at once;
    // 2. if only one said yes, call its release. Otherwise it would hold food or a place for an order that was refused
    AvailabilityResult reserve(long orderId, long slotId, Map<DishChoice, Integer> portions);

    /**
     * The kitchen starts to prepare the order: its ingredients are used. From now on the reservation is final.
     *
     * <p>Calling it again for the same order changes nothing.
     *
     * @throws IllegalStateException if the order has no reservation, or it was released
     */
    void consume(long orderId);

    /**
     * The order was cancelled, rejected or expired <b>before preparation</b>: everything it reserved is free again.
     *
     * <p>For the caller: do not call it once preparation has started. Capacity would give the place to another
     * customer, although the kitchen has already worked on this order. Only ordering knows the state of the order, so
     * nobody else can check this.
     *
     * <p>Calling it again, or for an order that has no reservation, changes nothing.
     */
    void release(long orderId);
}
