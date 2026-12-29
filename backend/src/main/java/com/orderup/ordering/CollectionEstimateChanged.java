package com.orderup.ordering;

import java.time.Instant;

/**
 * Event: the staff published a new collection estimate, for example because of a delay. Notification listens to it to
 * tell the customer.
 *
 * @param customerId  the user to tell
 * @param newEstimate when the staff expect the order to be ready
 * @param changedAt   when the staff published this estimate, not when the event arrives
 */
// Spring Modulith delivers each event separately, and sends a failed one again later. So an old estimate can arrive
// after a newer one: notification compares changedAt and ignores the old one, or the customer would come at the wrong
// time
public record CollectionEstimateChanged(long orderId, String reference, long customerId, Instant newEstimate,
                                        Instant changedAt) {
}
