package com.orderup.inventory;

import java.math.BigDecimal;

/**
 * An ingredient that is not enough for an order, with both quantities in its unit.
 *
 * <p>Only for availability, which translates it into dishes ("only 2 margheritas left"). Customers and ordering
 * never see ingredient quantities.
 *
 * @param requested how much the whole order needs
 * @param available how much new orders can use, always less than requested. Zero when nothing is left
 */
public record Shortage(long ingredientId, BigDecimal requested, BigDecimal available) {
}
