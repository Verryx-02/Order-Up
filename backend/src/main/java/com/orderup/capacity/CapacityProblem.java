package com.orderup.capacity;

/**
 * Why an order does not fit. All of these are normal during a rush, so they are results and not exceptions.
 *
 * <p>Sealed: a switch must handle every case to compile.
 */
public sealed interface CapacityProblem {

    /**
     * The slot does not exist, the manager removed it while the customer was choosing, or it belongs to a service
     * period that customers cannot order for yet.
     */
    record SlotNotOffered(long slotId) implements CapacityProblem {
    }

    /** Other orders took all the places: the customer must choose another slot. */
    record SlotFull(long slotId) implements CapacityProblem {
    }

    /**
     * The slot does not take orders any more. A slot closes some minutes before it starts, because the kitchen needs
     * time to cook: the rule is in {@link CapacityReservations}. It happens for example when the customer keeps the
     * page open for a long time.
     */
    record SlotClosed(long slotId) implements CapacityProblem {
    }

    /**
     * The limit of a dish allows fewer portions than requested.
     *
     * @param requested how many portions of the dish the whole order has
     * @param left      how many portions the limit still allows, always fewer than requested. Zero when nothing is left
     */
    record DishLimitExceeded(long dishId, int requested, int left) implements CapacityProblem {
    }
}
