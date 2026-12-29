package com.orderup.ordering;

import java.util.List;

/**
 * The orders that the kitchen works on. Used by kitchen for its board.
 *
 * <p>Ordering owns the state of the order. Who prepares which order belongs to kitchen.
 *
 * <p>Each change runs inside the transaction of the caller, together with everything that follows from it: the
 * ingredients are consumed or released, and the payment of a rejected or cancelled order is cancelled too. If the
 * customer already paid, the customer gets the money back.
 *
 * <p>Every change throws {@link IllegalArgumentException} if the order does not exist.
 */
// Two people can change the same order at the same moment. The order has a version number, so the second save fails and
// the user gets "409 Conflict" (ADR 0004). If the first change is already saved, the second one gets NotAllowed
public interface KitchenOrders {

    /**
     * Returns the orders that are submitted, accepted or in preparation, sorted by the start of their collection slot.
     */
    List<KitchenOrder> onTheBoard();

    /** Accepts a submitted order. */
    StateChangeResult accept(long orderId);

    /**
     * Rejects a submitted order, and releases everything it reserved.
     *
     * @param reason shown to the customer
     * @throws IllegalArgumentException if the reason is blank
     */
    StateChangeResult reject(long orderId, String reason);

    /** Starts to prepare an accepted order. From now on the customer cannot cancel it. */
    StateChangeResult startPreparing(long orderId);

    /** Marks an order in preparation as ready to be collected. */
    StateChangeResult markReady(long orderId);

    /**
     * Cancels an order that is submitted, accepted or in preparation.
     *
     * <p>Before preparation, everything it reserved is free again. After, the ingredients are already used, and its
     * place and portions stay taken. In both cases, a customer who already paid gets the money back.
     *
     * @param reason shown to the customer
     * @throws IllegalArgumentException if the reason is blank
     */
    // Call release of availability only if preparation has not started: availability cannot check it
    StateChangeResult cancel(long orderId, String reason);
}
