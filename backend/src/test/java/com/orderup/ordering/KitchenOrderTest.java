package com.orderup.ordering;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that what the kitchen sees of an order never changes after it is created. */
class KitchenOrderTest {

    static final Instant HALF_PAST_TWELVE = Instant.parse("2026-12-28T11:30:00Z");

    /** The order keeps its own copy of the items: emptying the list that created it must not empty the order. */
    @Test
    void theOrderDoesNotChangeWithTheOriginalList() {
        var margherita = new KitchenItem("Margherita", List.of(), 2);
        var items = new ArrayList<>(List.of(margherita));
        var order = new KitchenOrder(42, "A42", OrderState.ACCEPTED,
                HALF_PAST_TWELVE, HALF_PAST_TWELVE.plusSeconds(900), items);

        items.clear();

        assertThat(order.items()).containsExactly(margherita);
    }

    /** The item keeps its own copy of the options: without it, the kitchen could prepare the wrong dish. */
    @Test
    void theItemDoesNotChangeWithTheOriginalList() {
        var options = new ArrayList<>(List.of("Large", "Extra mozzarella"));
        var item = new KitchenItem("Margherita", options, 1);

        options.clear();

        assertThat(item.options()).containsExactly("Large", "Extra mozzarella");
    }
}
