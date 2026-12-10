# In scope

- A single restaurant with multiple staff members,
- a realistic lunch or evening rush, including:
	- limited portions,
	- collection capacity,
	- changes in availability,
- the shared technical requirements and the course framework.


# Out of scope

- Supplier integration,
- automatic purchasing,
- real payment processing.


# Actors involved

- Customer,
- Restaurant manager,
- Kitchen staff,
- Collection staff.

External services:

- email delivery (a local test mailbox is sufficient),
- payment sandbox or local simulator,
- LLM.


# The platform should

- Coordinate takeaway orders from menu selection through preparation to collection.


# The web application

For customers:

- menu browsing, ordering, payment and tracking,
- conversational menu assistant in the ordering flow.

For authorized staff:

- menu, recipe, stock and capacity administration,
- kitchen board,
- collection handling,
- service summaries.


# The small-device application (Android and/or IOS)

For customers on the go:

- registration and login,
- menu browsing, cart and checkout,
- order tracking and collection references,
- conversational menu assistant in the ordering flow.

For kitchen staff during service (staff view):

- inspect assigned orders,
- update preparation status,
- view ingredient availability,
- record waste.


---

# Users and permissions

## All users (customers and staff)

- Change their password,
- recover a forgotten password through a time-limited, single-use link delivered to their registered email address,
- both flows are accessible from both applications.

## Customer

- Register, log in, log out and manage their account,
- browse the menu and customize meals,
- edit the cart (quantities and options) and inspect an itemized total,
- choose among the available collection slots,
- choose how to pay,
- follow their order's progress,
- cancel an order before preparation starts,
- inspect previous orders and receipts,
- can access **only their own** orders and payment information,
- cannot self-assign staff roles.

## Restaurant manager

- Maintain the menu, recipes and stock,
- assign staff roles,
- review orders, sales totals, cancellations and preparation times for a selected service period, with paid, refunded and unpaid amounts distinguished.

## Kitchen staff

- Manage preparation,
- record ingredient usage or waste.

## Collection staff

- Confirm handover using the order reference,
- record the payment of pay-on-collection orders.

## Staff (exact role still to be assigned)

- Manage availability and mark dishes as unavailable,
- organize kitchen work: take responsibility for an order and mark it as preparing or ready,
- record deliveries, corrections and waste ("authorized staff"),
- view low-stock warnings ("authorized staff"),
- reject or cancel orders, always with a reason,
- publish a revised collection estimate,
- close an uncollected order, with a reason.


---

# Menu and dishes

- Dishes are organized in categories,
- each dish has a description, a price and photos,
- each dish has ingredient and allergen information, maintained by the restaurant,
- dishes support defined options (e.g. portion size, extras) with:
	- explicit price differences,
	- valid combinations.

# Ingredients and recipes

- Each ingredient has a quantity and one consistent unit,
- recipes define the ingredient quantities needed for each:
	- dish,
	- portion size,
	- allowed customization.

# Stock

- Three values are tracked:
	- **on hand**,
	- **reserved** for orders,
	- **available** for new orders.
- Every stock movement is kept in a history,
- low stock raises a warning.

# Availability and portions

- Service hours are defined,
- a dish can have an optional limit for a service period,
- orderable quantities are derived from:
	- available ingredients,
	- recipe requirements,
	- service-period limits,
	- ingredients shared across dishes.

# Reservation and consumption of resources

| Event | Effect |
|---|---|
| Order submitted | Ingredients and capacity are reserved together |
| Preparation starts | Reserved ingredients are consumed |
| Order fails or is cancelled before preparation | Unused reservations are released |
| Online payment deadline expires | Unused stock and capacity are released |
| Order cancelled after preparation | Consumed ingredients are **not** restored automatically |
| Uncollected order closed | Prepared food does **not** return to stock |

Reservation must prevent overselling during simultaneous purchases.

# Checkout

- At checkout the platform rechecks:
	- prices,
	- ingredient stock for the entire cart, extras included,
	- portion limits,
	- collection slot availability.
- If something changed, the customer must confirm the changes before the order is accepted.

# Collection slots

- Each slot has a configured order capacity.

# Orders

- States: **submitted, accepted, preparing, ready, collected, rejected, cancelled**,
- every state is tracked with a timestamp,
- permitted transitions, and who can perform them, must be defined,
- repeated submission must not create duplicate orders,
- each submitted order keeps its selected options and agreed prices, even if the menu changes later,
- each order has a reference and a status timeline,
- knowing a reference does not let an unrelated customer see the order.

Main path (the permitted transitions are still to be defined, see Open questions):

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Submitted
    Submitted --> Accepted
    Accepted --> Preparing
    Preparing --> Ready
    Ready --> Collected
    Collected --> [*]

    Submitted --> Rejected
    Submitted --> Cancelled
    Accepted --> Cancelled
    Rejected --> [*]
    Cancelled --> [*]
```

# Payment

- Two methods:
	- payment on collection,
	- simulated online payment.
- Payment status is tracked separately from preparation status,
- failed and repeated payment confirmations are handled,
- refunds are simulated for eligible cancellations.

Online payment:

- preparation starts only after the payment is confirmed,
- orders awaiting payment have a visible deadline and expire after it,
- a late payment on an expired order triggers a simulated refund or a staff resolution; the order is not reopened automatically.

Payment on collection:

- follows a separate approval path.

# Kitchen board

- Shows accepted orders, sorted by planned collection time,
- shows meal options and preparation status,
- stays consistent when several staff members use it at once.

# Collection and notifications

- Customers receive in-app notifications for:
	- acceptance,
	- delays,
	- readiness,
	- cancellation.
- Handover is confirmed only once per order,
- closing an uncollected order preserves its payment record.

# Conversational menu assistant (LLM)

The customer can, from either application:

- describe preferences in everyday language (e.g. "Something warm, not too spicy, with no meat, and under 15 euros"),
- ask follow-up questions.

The assistant must:

- interpret preferences and explain its suggestions,
- base suggestions on the actual menu, the allowed customizations and the ingredient availability after existing reservations,
- propose only meals that fit recipe quantities, prices, available stock and dietary constraints,
- suggest an available alternative or an explicitly permitted substitution when a dish or extra cannot be prepared, and explain the difference,
- show unresolved dietary questions explicitly,
- require confirmation before adding items to the cart.

The assistant must never:

- invent dishes, substitutions or stock levels,
- infer allergen safety from a dish name or from missing information.

Suggestions do not reserve ingredients: stock is rechecked at checkout.


---

# Optional features

## Table reservations

- Customers reserve a table from either app (date, time, party size),
- they can view, reschedule or cancel their own bookings,
- managers configure tables, seating capacities, opening hours and reservation durations,
- availability accounts for overlapping bookings; no double-booking, even with simultaneous requests,
- authorized front-of-house staff manage reservations and record arrivals, cancellations and no-shows,
- confirmations and reminders are sent,
- tables are released according to a documented cancellation or no-show policy,
- no meal preorder is required.

## Repeat orders and favorites

- Save favorite dishes,
- start a new cart from a previous order,
- recheck prices, options and availability before checkout.

## Group orders

- Several customers add meals to a shared cart before a deadline,
- a designated organizer confirms and pays for the combined order.

## Scheduled preorders

- Order for a future service period, using that period's menu and capacity,
- the cancellation cutoff is visible before confirmation.

## Kitchen stations

- Preparation is divided into stations (e.g. hot food, drinks),
- every station's work must be complete before the whole order is ready.

## Loyalty program

- Points are awarded for completed purchases and redeemed for a defined reward,
- points are reversed when a purchase is refunded,
- duplicate awards are prevented.

## Pickup codes

- The customer app shows a scannable code,
- collection staff scan it to open the handover action,
- a code cannot be used to collect twice.

## Customer feedback

- Customers are invited to rate a collected order and leave private feedback for management,
- only the customer who placed the order can do it.


---

# Open questions

These points are not defined in the project description: we have to decide them (or ask the teacher).

## Roles

- [ ] How are staff accounts created, and who creates the first manager?
- [ ] Can one person have several roles, or also order as a customer?
- [ ] Which roles can do each action listed under "Staff (exact role still to be assigned)"?
- [ ] Who configures service hours, dish limits and slot capacity?

## Order lifecycle

- [ ] Which transitions are permitted, and who performs each one?
- [ ] Who accepts or rejects a submitted order? Is any acceptance automatic?
- [ ] What is the approval path of a pay-on-collection order?
- [ ] In which state is an order while it awaits online payment, and in which state does it end when it expires?
- [ ] How long is the payment deadline?
- [ ] In which state does a closed uncollected order end?
- [ ] Which cancellations are eligible for a refund?

## Stock, slots and kitchen

- [ ] When is slot and dish-limit capacity released or considered used?
- [ ] How long is a collection slot?
- [ ] "Record ingredient usage": what is recorded manually, given that reserved ingredients are consumed when preparation starts?
- [ ] "Assigned orders": do staff only take orders themselves, or can someone assign them?

## Menu assistant

- [ ] Which dish attributes are needed to answer preferences (e.g. warm, spicy, meat-free)?
- [ ] Who defines the permitted substitutions?

## Course

- [ ] Which optional features do we implement?
