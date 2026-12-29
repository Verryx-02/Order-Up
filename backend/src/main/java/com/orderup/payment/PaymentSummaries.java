package com.orderup.payment;

import java.util.Set;

/** The totals of many payments. Used by reporting for the summary of a service period. */
public interface PaymentSummaries {

    /**
     * Adds up the payments of these orders.
     *
     * @param orderIds the orders of the service period, which reporting gets from ordering: payment does not know when
     *                 an order is collected. If empty, all the totals are zero
     * @throws IllegalArgumentException if an order has no payment
     */
    PaymentTotals totalsOf(Set<Long> orderIds);
}
