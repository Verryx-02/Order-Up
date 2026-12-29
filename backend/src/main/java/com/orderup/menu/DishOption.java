package com.orderup.menu;

import java.math.BigDecimal;

/**
 * Something the customer can change in a dish.
 *
 * @param priceDifference can be zero ("no basil") or negative ("small")
 * @param addedAllergens  what the option adds to the allergens of the dish. An option never removes one: "no cheese"
 *                        does not make a dish safe for someone who is allergic to milk. If they are not
 *                        declared, the allergens of the dish with this option are unknown
 * @param addedMeat       whether the option adds meat, for example "extra ham". Like for the allergens, an option never
 *                        makes a dish meat-free: "no ham" does not. If it is not declared, nobody knows whether a
 *                        meat-free dish with this option is still meat-free
 */
// No spiciness here, to keep it simple: a wrong level is annoying, but it does not break a dietary choice
public record DishOption(long id, String name, BigDecimal priceDifference, AllergenInfo addedAllergens,
                         MeatContent addedMeat) {
}
