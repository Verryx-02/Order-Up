/**
 * Payments of the orders, and their refunds.
 *
 * <p>The types in this package are what the other modules can use. Each interface serves one need, so a module
 * never sees operations it does not use.
 *
 * <p>What people do does not belong here, because no module calls it: collection staff record that a customer paid at
 * the counter. It goes in a sub-package, behind a REST controller.
 *
 * <p><b>Only payment on collection for now.</b> The team has not decided yet how to build online payment, or whether
 * to build it. It would add the payment method, the start of an online payment, and the events that tell ordering
 * whether it succeeded. The interfaces here would stay as they are.
 *
 * <p>All amounts are in euros. Order IDs are only labels here: payment does not depend on ordering.
 */
package com.orderup.payment;
