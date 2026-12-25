# Code

Code diagram, level 4 of the [C4 model](README.md): the classes inside a module.

We do not draw every module: classes change often, so a drawing would soon be wrong, and the IDE can generate one from the code.
The names are examples, written before the code.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
classDiagram
    namespace ordering_adapters {
        class OrderController
        class JpaOrderRepository
        class AvailabilityAdapter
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
        class OrderReservation {
            <<interface>>
            reserve(order)
        }
    }
    namespace availability_public {
        class ReserveItems {
            <<interface>>
            reserve(orderId, items, slot)
        }
    }
    namespace availability_core {
        class AvailabilityService
    }

    OrderController --> SubmitOrder : calls
    OrderService ..|> SubmitOrder
    OrderService --> Order : uses
    OrderService --> OrderRepository : uses
    OrderService --> OrderReservation : uses
    JpaOrderRepository ..|> OrderRepository
    AvailabilityAdapter ..|> OrderReservation
    AvailabilityAdapter --> ReserveItems : calls
    AvailabilityService ..|> ReserveItems
```

How to read it:

- A dashed line with a triangle means "implements". A solid arrow means "depends on".
- The core of `ordering` knows only its own interfaces. Only `AvailabilityAdapter` knows that `availability` exists.
- In the tests of `OrderService`, a fake replaces each adapter.
- `availability` shows the others only its interfaces, here `ReserveItems`. `AvailabilityService` stays hidden and can change freely.
