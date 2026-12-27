package com.orderup.inventory;

import java.util.List;

/**
 * The answer to {@link StockReservations#reserve}.
 *
 * <p>Sealed: a switch must handle both cases to compile.
 */
public sealed interface ReservationResult {

    /** All the requested quantities are reserved. */
    record Reserved() implements ReservationResult {
    }

    /**
     * Nothing is reserved.
     *
     * <p>For the caller: unlike an exception, this result does not undo the transaction. If something else was
     * already changed for the same order, for example its slot was reserved in capacity, the caller must undo it.
     * The same holds the other way round: when the slot is full, the ingredients reserved here must be undone.
     *
     * @param shortages every ingredient that is short, not only the first one found
     */
    record NotEnough(List<Shortage> shortages) implements ReservationResult {

        public NotEnough {
            if (shortages.isEmpty()) {
                throw new IllegalArgumentException("NotEnough must say which ingredients are short");
            }
            shortages = List.copyOf(shortages);
        }
    }
}
