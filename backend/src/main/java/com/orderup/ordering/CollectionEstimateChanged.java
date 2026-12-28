package com.orderup.ordering;

import java.time.Instant;

/**
 * Event: the staff published a new collection estimate, for example because of a delay. Notification listens to it to
 * tell the customer.
 *
 * @param customerId  the user to tell
 * @param newEstimate when the staff expect the order to be ready
 */
public record CollectionEstimateChanged(long orderId, String reference, long customerId, Instant newEstimate) {
}
