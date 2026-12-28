package com.orderup.ordering;

import java.time.Instant;
import java.util.Map;

/**
 * What the summary of a service period needs to know about an order. The amounts are in payment, by order ID.
 *
 * @param reachedAt when the order entered each state. A state that it never reached is not in the map. The preparation
 *                  time goes from PREPARING to READY
 */
public record OrderReport(long orderId, OrderState state, Map<OrderState, Instant> reachedAt) {

    public OrderReport {
        reachedAt = Map.copyOf(reachedAt);
    }
}
