package com.orderup.menu;

import java.math.BigDecimal;

/**
 * Something the customer can change in a dish.
 *
 * @param priceDifference can be zero ("no basil") or negative ("small")
 * @param addedAllergens  what the option adds to the allergens of the dish. An option never removes one: "no cheese"
 *                        does not make a dish safe for someone who is allergic to milk. If they are not
 *                        declared, the allergens of the dish with this option are unknown
 */
public record DishOption(long id, String name, BigDecimal priceDifference, AllergenInfo addedAllergens) {
}
