# Code

Code diagram, level 4 of the [C4 model](README.md): the classes inside a module.

We do not draw every module: classes change often, so a drawing would soon be wrong, and the IDE can generate one from the code.
This example shows the structure that every module follows, with the most critical case: `ordering` reserves ingredients in `inventory`.
The names are examples, written before the code.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
classDiagram
    namespace ordering_adapters {
        class OrderController
        class JpaOrderRepository
        class InventoryAdapter
    }
    namespace ordering_core {
        class SubmitOrder {
            <<interface>>
            submit(cart) OrderReference
        }
        class OrderService
        class Order
        class OrderRepository {
            <<interface>>
            save(order)
        }
        class StockReservation {
            <<interface>>
            reserve(ingredients)
        }
    }
    namespace inventory_public {
        class ReserveStock {
            <<interface>>
            reserve(ingredients)
        }
    }
    namespace inventory_core {
        class StockService
    }

    OrderController --> SubmitOrder : calls
    OrderService ..|> SubmitOrder
    OrderService --> Order : uses
    OrderService --> OrderRepository : uses
    OrderService --> StockReservation : uses
    JpaOrderRepository ..|> OrderRepository
    InventoryAdapter ..|> StockReservation
    InventoryAdapter --> ReserveStock : calls
    StockService ..|> ReserveStock
```

How to read it:

- A dashed line with a triangle means "implements". A solid arrow means "depends on".
- The core of `ordering` knows only its own interfaces. Only `InventoryAdapter` knows that `inventory` exists.
- In the tests of `OrderService`, a fake replaces each adapter.
- `inventory` shows the others only its interfaces, here `ReserveStock`. `StockService` stays hidden and can change freely.
