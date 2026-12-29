package com.orderup.menu;

import java.math.BigDecimal;
import java.util.List;

/**
 * One portion of a dish with the chosen options and the current prices, in detail for the itemized total.
 *
 * <p>For ordering: a submitted order stores a copy of the names and the prices, not only the IDs. The order must keep
 * them even if the menu changes later.
 *
 * @param basePrice the price of one portion without options
 */
public record PricedDish(long dishId, String name, BigDecimal basePrice, List<PricedOption> options) {

    public PricedDish {
        options = List.copyOf(options);
    }

    /** Returns the price of one portion, options included. */
    public BigDecimal price() {
        return options.stream().map(PricedOption::priceDifference).reduce(basePrice, BigDecimal::add);
    }
}
