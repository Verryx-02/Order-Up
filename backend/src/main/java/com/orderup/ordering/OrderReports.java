package com.orderup.ordering;

import java.time.Instant;
import java.util.List;

/** The orders of a stretch of time, in any state. Used by reporting for the summary of a service period. */
public interface OrderReports {

    /**
     * Returns the orders whose collection slot starts in this time, rejected and cancelled ones included.
     *
     * <p>The time of the slot counts, not the time of the submission: an order submitted in the morning for lunch
     * belongs to lunch.
     *
     * @param from included
     * @param to   not included
     */
    List<OrderReport> ordersBetween(Instant from, Instant to);
}
