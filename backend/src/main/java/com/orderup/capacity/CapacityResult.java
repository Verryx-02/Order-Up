package com.orderup.capacity;

import java.util.List;

/**
 * The answer to {@link CapacityReservations#reserve}.
 *
 * <p>Sealed: a switch must handle both cases to compile.
 */
public sealed interface CapacityResult {

    /**
     * The place and the portions are reserved.
     *
     * @param slot the reserved slot. Ordering needs its time for the kitchen board, sorted by collection time, but
     *             does not depend on capacity: availability passes it on
     */
    record Reserved(CollectionSlot slot) implements CapacityResult {
    }

    /**
     * Nothing is reserved.
     *
     * <p>For the caller: unlike an exception, this result does not undo the transaction. If inventory reserved the
     * ingredients of the same order, the caller must release them there.
     *
     * @param problems everything that does not fit, not only the first problem found. If the slot does not exist, its
     *                 service period is unknown, so the dish limits cannot be checked
     */
    record NotReserved(List<CapacityProblem> problems) implements CapacityResult {

        public NotReserved {
            if (problems.isEmpty()) {
                throw new IllegalArgumentException("NotReserved must say what does not fit");
            }
            problems = List.copyOf(problems);
        }
    }
}
