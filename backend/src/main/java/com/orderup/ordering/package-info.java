/**
 * Carts and orders, from the checkout to the handover.
 *
 * <p>The types in this package are what the other modules can use. Each interface serves one need, so a module
 * never sees operations it does not use. Notification calls nothing here: it only listens to the events.
 *
 * <p>What people do does not belong here, because no module calls it: customers fill the cart, submit, follow and
 * cancel their orders, collection staff confirm the handover, publish a new collection estimate and close uncollected
 * orders. It goes in a sub-package, behind a REST controller.
 */
package com.orderup.ordering;
