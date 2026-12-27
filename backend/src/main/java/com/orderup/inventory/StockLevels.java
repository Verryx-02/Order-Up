package com.orderup.inventory;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

/** How much of each ingredient new orders can use. Used by availability to count the portions left. */
public interface StockLevels {

    /**
     * Returns the available quantity of each ingredient: on hand minus reserved.
     *
     * <p>The answer can be out of date a moment later, because another customer may order in the meantime.
     * It is good for showing the portions left, never for deciding whether an order fits:
     * only {@link StockReservations#reserve} decides that.
     *
     * @return one entry for each requested ingredient, zero when nothing is left
     * @throws IllegalArgumentException if an ingredient does not exist; the message names its ID
     */
    Map<Long, BigDecimal> available(Set<Long> ingredientIds);
}
