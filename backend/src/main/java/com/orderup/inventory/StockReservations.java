package com.orderup.inventory;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Reserves ingredients for an order. Used by availability.
 *
 * <p>A reservation ends in one of two ways, never both: {@link #consume} or {@link #release}.
 *
 * <pre>
 *                        on hand   reserved   available (on hand - reserved)
 * start                     1000          0        1000
 * reserve 300               1000        300         700
 * then either consume        700          0         700
 * or release                1000          0        1000
 * </pre>
 *
 * <p>The order ID is only a label on the reservation: inventory knows nothing else about the order.
 *
 * <p>Every method runs inside the transaction of the caller, so that stock, capacity and order change together
 * or not at all (ADR 0008).
 */
// Every method locks the stock rows in order of ingredient ID: two transactions that lock the same rows in a different
// order would wait for each other forever (ADR 0004)
public interface StockReservations {

    /**
     * Reserves all the quantities, or none of them if even one ingredient is short.
     *
     * <p>Running out of an ingredient is normal during a rush, so it is a result and not an exception.
     *
     * @param orderId    the order must already have its ID, so ordering saves it first, in the same transaction
     * @param quantities how much of each ingredient the whole order needs, by ingredient ID, in the unit of the
     *                   ingredient. Dishes can share an ingredient: the caller adds their quantities together
     * @throws IllegalArgumentException if there are no quantities, an ingredient does not exist or a quantity is not
     *                                  positive
     * @throws IllegalStateException    if the order already has a reservation
     */
    ReservationResult reserve(long orderId, Map<Long, BigDecimal> quantities);

    /**
     * Uses the reserved ingredients, because the kitchen starts to prepare the order.
     *
     * <p>Calling it again for the same order changes nothing.
     *
     * @throws IllegalStateException if the order has no reservation, or it was released: the kitchen would use
     *                               ingredients that nobody set aside
     */
    // No quantities here: the recipe may have changed since the order was submitted, so we use what we reserved.
    // For this reason the implementation stores the quantities of each reservation.
    // It must also remember how each reservation ended, instead of deleting it: otherwise a repeated consume looks like
    // an order without a reservation, and throws
    void consume(long orderId);

    /**
     * Makes the reserved ingredients available again, because the order will not be prepared.
     *
     * <p>The order was cancelled, rejected or expired <b>before preparation</b>, or something else that it needs
     * could not be reserved.
     *
     * <p>Changes nothing if there is nothing to release: the order has no reservation, it was already released,
     * or it was already consumed, because used food does not return to the stock.
     */
    // The same cancellation can arrive twice. The order ID makes the second call harmless: with quantities
    // instead, it would free the ingredients of another order
    void release(long orderId);
}
