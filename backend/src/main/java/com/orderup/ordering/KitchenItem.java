package com.orderup.ordering;

import java.util.List;

/**
 * Portions of the same dish with the same options.
 *
 * @param dish    the name of the dish when the order was submitted, even if the menu changed later
 * @param options the names of the chosen options, empty for the default dish
 */
public record KitchenItem(String dish, List<String> options, int portions) {

    public KitchenItem {
        options = List.copyOf(options);
    }
}
