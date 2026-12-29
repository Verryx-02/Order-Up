package com.orderup.ordering;

/**
 * The answer to a change of state in {@link KitchenOrders}.
 *
 * <p>Sealed: a switch must handle both cases to compile.
 */
public sealed interface StateChangeResult {

    /** The order is in the new state. */
    record Changed() implements StateChangeResult {
    }

    /**
     * The order did not change, because its current state does not allow it. It is normal when several people use the
     * board: someone else was faster, or the customer cancelled.
     *
     * @param current the state of the order now, to show on the board
     */
    record NotAllowed(OrderState current) implements StateChangeResult {
    }
}
