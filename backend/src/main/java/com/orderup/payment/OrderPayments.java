package com.orderup.payment;

import java.math.BigDecimal;

/**
 * The payment of each order. Used by ordering.
 *
 * <p>An order has one payment, and its amount never changes:
 *
 * <pre>
 * open      UNPAID
 * then      UNPAID to PAID        when the staff record the payment
 * cancel    UNPAID to CANCELLED   nothing to pay any more
 *           PAID to REFUNDED      the customer gets the money back
 * </pre>
 *
 * <p>Every method runs inside the transaction of the caller, so that order and payment change together or not at all.
 */
// cancel and the staff who record a payment can arrive together. The implementation locks the payment row, so that the
// second one sees what the first one did: otherwise the customer could pay for a cancelled order and get no refund
public interface OrderPayments {

    /**
     * Creates the payment of a new order, still to be paid.
     *
     * @param amount the total that the customer agreed to when submitting the order
     * @throws IllegalArgumentException if the amount is not positive
     * @throws IllegalStateException    if the order already has a payment
     */
    void open(long orderId, BigDecimal amount);

    /**
     * Returns the status of the payment, for example to check that the customer paid before the handover.
     *
     * @throws IllegalArgumentException if the order has no payment
     */
    PaymentStatus statusOf(long orderId);

    /**
     * Cancels the payment: the customer does not have to pay, or gets the money back if already paid.
     *
     * <p>Refunds are simulated: no real money moves.
     *
     * <p>For the caller: call it for <b>every</b> order that is rejected or cancelled, whoever cancels it. The customer
     * does not get the food, so the customer does not pay. Do not call it for a NOT_COLLECTED order: there is no
     * refund, and the payment stays as it is.
     *
     * <p>Calling it again for the same order changes nothing, so nobody gets the money back twice.
     *
     * @throws IllegalArgumentException if the order has no payment
     */
    void cancel(long orderId);
}
