/**
 * Ingredient stock.
 *
 * <p>The types in this package are what the other modules can use. Each interface serves one need, so a module
 * never sees operations it does not use.
 *
 * <p>What people do with the stock (deliveries, corrections, waste, reading on hand and reserved) does not belong
 * here: no module calls it. It goes in a sub-package, behind a REST controller.
 */
package com.orderup.inventory;
