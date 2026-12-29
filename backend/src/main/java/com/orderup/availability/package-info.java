/**
 * Answers one question: can we prepare this? (ADR 0008)
 *
 * <p>It combines menu (recipes, dishes marked as unavailable), inventory (stock) and capacity (slots, dish limits).
 * It stores nothing: inventory and capacity store the reservations.
 *
 * <p>The types in this package are what the other modules can use. They never mention ingredients, quantities or
 * types of inventory and capacity, so ordering and assistant do not depend on those modules. They do use
 * {@link com.orderup.menu.DishChoice}, because ordering and assistant depend on menu anyway.
 *
 * <p>The web app and the Android app read the portions left through a REST controller, in a sub-package.
 */
package com.orderup.availability;
