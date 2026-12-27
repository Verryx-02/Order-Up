/**
 * Service hours, collection slots and dish limits.
 *
 * <p>The types in this package are what the other modules can use. Each interface serves one need, so a module
 * never sees operations it does not use.
 *
 * <p>What people do does not belong here, because no module calls it: customers list the free slots, managers set
 * the service hours, the slots and the limits. It goes in a sub-package, behind a REST controller.
 *
 * <p>Dish IDs and order IDs are only labels here: capacity does not depend on menu or ordering.
 */
package com.orderup.capacity;
