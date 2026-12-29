package com.orderup.menu;

import java.math.BigDecimal;

/** A chosen option. The price difference can be zero ("no basil") or negative ("small"). */
public record PricedOption(long optionId, String name, BigDecimal priceDifference) {
}
