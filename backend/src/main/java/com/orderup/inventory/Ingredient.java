package com.orderup.inventory;

/**
 * An ingredient and the unit we measure it in.
 *
 * <p>Every quantity of this ingredient, in recipes and in the stock, is in this unit. Quantities travel between
 * modules as plain numbers, so changing the unit would silently change the meaning of the existing ones.
 */
public record Ingredient(long id, String name, Unit unit) {
}
