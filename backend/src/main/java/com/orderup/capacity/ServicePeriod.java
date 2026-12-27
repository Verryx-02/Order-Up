package com.orderup.capacity;

import java.time.Instant;

/** A stretch of time in which the restaurant serves, for example today's lunch. The end is not included. */
public record ServicePeriod(long id, Instant start, Instant end) {
}
