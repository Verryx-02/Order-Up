package com.orderup.ordering;

import java.time.Instant;

/**
 * Event: an order entered a new state, SUBMITTED included. Notification listens to it to tell the customer.
 *
 * @param customerId the user to tell
 * @param reason     why the staff rejected or cancelled the order, or closed it because nobody collected it. Empty in
 *                   every other case
 * @param changedAt  when the order entered the new state, not when the event arrives. Events can arrive in the wrong
 *                   order: this time tells which change is the latest
 */
// An event and not a call, because ordering does not need to know who is interested. Spring Modulith saves it in the
// table event_publication and delivers it after the transaction, so a problem in a listener never undoes the change
public record OrderStateChanged(long orderId, String reference, long customerId, OrderState newState, String reason,
                                Instant changedAt) {
}
