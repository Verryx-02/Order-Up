package com.orderup.ordering;

import java.time.Instant;
import java.util.List;

/**
 * An order as the kitchen sees it: what to prepare and for when, without prices and without the customer.
 *
 * @param reference     the reference that the customer shows at the collection desk
 * @param collectionEnd not included
 */
public record KitchenOrder(long id, String reference, OrderState state, Instant collectionStart, Instant collectionEnd,
                           List<KitchenItem> items) {

    public KitchenOrder {
        items = List.copyOf(items);
    }
}
