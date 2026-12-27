/**
 * Dishes, options and recipes.
 *
 * <p>The types in this package are what the other modules can use. Each interface serves one need, so a module
 * never sees operations it does not use.
 *
 * <p>What people do does not belong here, because no module calls it: customers browse the menu and its photos,
 * managers edit dishes, options and recipes, staff mark a dish as unavailable. It goes in a sub-package, behind a
 * REST controller.
 *
 * <p>All prices are in euros.
 */
package com.orderup.menu;
