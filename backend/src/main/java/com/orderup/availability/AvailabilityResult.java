package com.orderup.availability;

import java.time.Instant;
import java.util.List;

/**
 * The answer to {@link OrderReservationService#reserve}.
 *
 * <p>Sealed: a switch must handle both cases to compile.
 */
public sealed interface AvailabilityResult {

    /**
     * Everything is reserved.
     *
     * @param collectionStart when the slot starts. Ordering stores both times with the order: the kitchen board is
     *                        sorted by collection time
     * @param collectionEnd   when the slot ends, not included
     */
    // Two times and not the CollectionSlot of capacity, otherwise ordering would depend on capacity
    record Reserved(Instant collectionStart, Instant collectionEnd) implements AvailabilityResult {
    }

    /**
     * Nothing is reserved.
     *
     * <p>For the caller: this result does not undo the transaction. Ordering has already saved the order to get its
     * ID, so it must roll the transaction back, or an order without a reservation stays in the database.
     *
     * @param problems everything that does not fit, not only the first problem found
     */
    record NotReserved(List<AvailabilityProblem> problems) implements AvailabilityResult {

        public NotReserved {
            if (problems.isEmpty()) {
                throw new IllegalArgumentException("NotReserved must say what does not fit");
            }
            problems = List.copyOf(problems);
        }
    }
}
