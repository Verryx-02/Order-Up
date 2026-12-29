package com.orderup.capacity;

import java.time.Instant;

/** A stretch of time in which customers collect their orders. The end is not included. */
public record CollectionSlot(long id, Instant start, Instant end) {
}
