# 0008. A module of its own for availability

- Status: accepted
- Date: 2026-12-22
- Categories: [#9.a System architecture](../../tech-stack/02-backend.md#9a-system-architecture)

## Context

The [requirements](../../requirements.md#availability-and-portions) derive the quantities that customers can order from recipes, available ingredients and dish limits. When an order is submitted, ingredients and capacity are reserved together.

So the same question, "can we prepare this?", comes up twice: when we show the portions left and when we reserve an order.
In the first design `menu` answered it to count the portions and `ordering` answered it again to reserve. The rule would live in two places.

What matters most is that each module does only one thing and that each rule has one owner.

## Decision

We add a module, **`availability`**, that answers only that question:

- It counts the portions left.
- It reserves, consumes and releases everything an order needs: ingredients, dish limits and collection slot.

It uses `menu` for recipes and dishes marked as unavailable, `inventory` for the stock, `capacity` for limits and slots.
It owns no data: `inventory` and `capacity` each store their own reservations, with the ID of the order.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Portions in `menu`, limits in `capacity` (first design) | No new module | `menu` has two jobs; `ordering` repeats the rule to reserve |
| Portions and limits in `menu` | No new module; `menu` has more of the data it needs to count the portions | `menu` also handles reservations made at the same time by many customers; `ordering` still repeats the rule for the ingredients |
| Portions in `inventory` | Close to the stock | `inventory` must know dishes, recipes and limits, and `menu` needs `inventory` for the ingredients: a cycle |
| Module `availability` that also stores the stock levels: on hand, reserved and available | Everything about availability in one module | A cycle: `inventory` changes the quantity on hand after a delivery, `availability` writes in the history of `inventory` what the kitchen uses |
| Module `availability` that also stores the reserved ingredients, with the quantity on hand in `inventory` | No cycle; `inventory` knows nothing about orders | The database cannot check that we never reserve more than we have. Our code must always lock both modules, or an order and a waste recorded at the same moment can oversell |
| **Module `availability`** | One owner for the rule; `menu` only describes what we offer; `ordering` knows nothing about recipes, stock or limits | One more module; one more step at checkout |

## Consequences

- **One transaction**: `ordering` calls `availability` directly, inside the transaction that saves the order. Either everything is reserved and the order is saved, or nothing changes.
- **`menu` still reads `inventory`**: Recipes need the names and units of the ingredients. `menu` never reads the stock levels.
- **The menu page needs two answers**: The web app reads the dishes from `menu` and the portions left from `availability`.
- **The portions shown can be out of date**: Another customer may order in the meantime. Only the reservation at checkout is binding.
- **The assistant reads `availability`**: The decision of [ADR 0005](0005-assistant-tools-in-backend.md) stays the same, but availability is now computed by `availability`, not by `inventory`.
