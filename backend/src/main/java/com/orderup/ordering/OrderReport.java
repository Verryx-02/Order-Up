package com.orderup.ordering;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

/**
 * What the summary of a service period needs to know about an order, so that the manager can review each one.
 *
 * <p>Whether the order was paid or refunded is not here: payment gives those totals for the whole period.
 *
 * @param reference the reference that the customer shows at the collection desk
 * @param total     the total that the customer agreed to when submitting the order, in euros. It stays the same if the
 *                  order is rejected or cancelled: do not count it as money received
 * @param reason    why the staff rejected or cancelled the order, or closed it because nobody collected it. Empty in
 *                  every other case
 * @param reachedAt when the order entered each state. A state that it never reached is not in the map. The preparation
 *                  time goes from PREPARING to READY
 */
public record OrderReport(long orderId, String reference, OrderState state, BigDecimal total, String reason,
                          Map<OrderState, Instant> reachedAt) {

    public OrderReport {
        reachedAt = Map.copyOf(reachedAt);
    }
}
