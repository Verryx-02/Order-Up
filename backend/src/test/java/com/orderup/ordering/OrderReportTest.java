package com.orderup.ordering;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that the times in a report never change after it is created. */
class OrderReportTest {

    /** The report keeps its own copy of the times: emptying the map that created it must not lose them. */
    @Test
    void theReportDoesNotChangeWithTheOriginalMap() {
        var submitted = Instant.parse("2026-12-28T11:00:00Z");
        var times = new EnumMap<>(Map.of(OrderState.SUBMITTED, submitted));
        var report = new OrderReport(42, "A42", OrderState.SUBMITTED, new BigDecimal("23.50"), "", times);

        times.clear();

        assertThat(report.reachedAt()).isEqualTo(Map.of(OrderState.SUBMITTED, submitted));
    }
}
