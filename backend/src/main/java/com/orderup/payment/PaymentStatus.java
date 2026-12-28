package com.orderup.payment;

/** The status of the payment of an order. It is separate from the state of the order. */
public enum PaymentStatus {

    /**
     * The customer still has to pay. The payment of an uncollected order stays like this when the order is closed.
     */
    UNPAID,

    /** The customer paid. */
    PAID,

    /** The order was cancelled before the customer paid: there is nothing to pay. */
    CANCELLED,

    /** The customer paid and got the money back. */
    REFUNDED
}
