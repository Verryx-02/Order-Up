# Components

Component diagram, level 3 of the [C4 model](README.md): the modules of the backend.

- Style: [modular monolith](../decisions/adr/0001-modular-monolith.md), [hexagonal](../decisions/adr/0002-hexagonal-architecture.md) inside each module
- Status: initial design, written before the code. Once the modules exist, the reference is the diagram that [Spring Modulith generates from the code](../tech-stack/01-repository-and-process.md#8-architecture-diagrams).

One backend program, split into modules.
Each module owns its data and exposes a small public interface; nobody else touches its tables or internals.
How each module is built inside (domain, ports, adapters) is detailed later, one file per module, from the [module template](module-template.md).

## Diagram

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
flowchart TB
    web["<b>Web app</b><br>[Container: Spring Boot, Thymeleaf, htmx]<br>Pages for customers and staff"]:::container

    subgraph backend["Backend [Container: Spring Boot]"]
        assistant["<b>assistant</b><br>[Component: Spring module]<br>Suggests meals"]:::component
        kitchen["<b>kitchen</b><br>[Component: Spring module]<br>Kitchen board"]:::component
        reporting["<b>reporting</b><br>[Component: Spring module]<br>Service summaries"]:::component
        notification["<b>notification</b><br>[Component: Spring module]<br>In-app notifications and emails"]:::component
        ordering["<b>ordering</b><br>[Component: Spring module]<br>Cart and order lifecycle"]:::component
        menu["<b>menu</b><br>[Component: Spring module]<br>Dishes, options and portions left"]:::component
        payment["<b>payment</b><br>[Component: Spring module]<br>Payments and refunds"]:::component
        inventory["<b>inventory</b><br>[Component: Spring module]<br>Ingredient stock"]:::component
        capacity["<b>capacity</b><br>[Component: Spring module]<br>Service hours, slots and dish limits"]:::component
        identity["<b>identity</b><br>[Component: Spring module]<br>Users, roles and login"]:::component
    end

    db[("<b>Database</b><br>[Container: PostgreSQL]<br>Separate tables for each module")]:::container
    llm["<b>LLM provider</b><br>[External system]"]:::external
    photos["<b>Photo storage</b><br>[Container: S3-compatible storage]<br>Dish photos"]:::container
    mail["<b>Email server</b><br>[External system]"]:::external
    payprov["<b>Payment provider</b><br>[External system]"]:::external

    web -->|"gets and sends all data [REST, JSON]"| backend
    backend -->|"reads and writes [SQL]"| db

    assistant -->|"reads dishes and portions"| menu
    kitchen -->|"reads orders, updates their state"| ordering
    reporting -->|"reads orders"| ordering
    reporting -->|"reads payments"| payment
    reporting -->|"reads service periods"| capacity
    notification -.->|"listens to order events"| ordering
    notification -.->|"listens to account events"| identity
    ordering -->|"reads prices and recipes"| menu
    ordering -->|"reserves, consumes and releases ingredients"| inventory
    ordering -->|"reserves and releases slots and dish limits"| capacity
    ordering -->|"requests payments and refunds, listens to results"| payment
    menu -->|"reads available stock"| inventory
    menu -->|"reads dish limits"| capacity

	menu -->|"stores photos [S3 API]"| photos
    assistant -->|"asks for suggestions [HTTPS]"| llm
    notification -->|"sends emails [SMTP]"| mail
    payment -->|"requests payments and refunds, gets the results [HTTPS]"| payprov

    classDef component fill:#85BBF0,stroke:#5D82A8,color:#000000
    classDef container fill:#2E73B8,stroke:#1F5082,color:#FFFFFF
    classDef external fill:#6B6B6B,stroke:#4A4A4A,color:#FFFFFF
    style backend fill:none,stroke:#6B6B6B,stroke-dasharray:5 5
```

How to read the arrows:

- Every arrow means "depends on"
- Dashed arrow: the first module only listens to the events that the second publishes.
- `ordering` does both with `payment`: it asks for a payment or a refund, then listens for the result.

## Modules

| Module         | Responsibility                                                                                                                                                                                                                        | Data it owns                                                                                                                  |
| -------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| `identity`     | Registration, login, account management, roles, password change and reset                                                                                                                                                             | Users, roles, password reset tokens                                                                                           |
| `menu`         | Categories, dishes, options, recipes, allergens, permitted substitutions; dishes marked as unavailable; computes how many portions can still be ordered, from the stock in `inventory`, the recipes and the dish limits in `capacity` | Categories, dishes and their availability, options and valid combinations, recipes, permitted substitutions, photo references |
| `inventory`    | Ingredient stock: on hand, reserved, available; reserve, consume, release; deliveries, corrections, waste; low-stock warnings                                                                                                         | Ingredients, stock levels, stock movement history                                                                             |
| `capacity`     | Service hours, collection slots and their capacity, dish limits per service period                                                                                                                                                    | Service periods, slots, slot reservations, dish limits                                                                        |
| `ordering`     | Cart, checkout recheck, order lifecycle and its timeline, rejection and cancellation, payment deadline expiry, collection estimate, handover, closing of uncollected orders                                                           | Carts, orders with agreed prices and options, status timeline                                                                 |
| `payment`      | Online (simulated) and pay-on-collection payments, duplicate confirmations, refunds                                                                                                                                                   | Payments, refunds                                                                                                             |
| `kitchen`      | Kitchen board; who prepares which order. The order state itself stays in `ordering`                                                                                                                                                   | Preparation assignments                                                                                                       |
| `notification` | In-app notifications and emails                                                                                                                                                                                                       | Notifications sent to each user                                                                                               |
| `assistant`    | Conversational menu assistant: turns preferences into suggestions based on the real menu                                                                                                                                              | Conversation history (if we keep it)                                                                                          |
| `reporting`    | Service summaries for the manager: sales, cancellations, preparation times                                                                                                                                                            | None, it only reads                                                                                                           |

## Design rules

| Rule                                              | How we apply it                                                                                                                                                                                                   |
| ------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **One responsibility per module**                 | Each module changes for one kind of reason: dishes, stock, opening hours, orders, payments and so on                                                                                                              |
| **Information hiding**                            | Only the owner reads and writes its tables                                                                                                                                                                        |
| **Modules show only interfaces**                  | The others see the interfaces of a module and the data they exchange, never its internal classes. <br>This matters most for `inventory`, `capacity` and `payment`, because other modules depend on them           |
| **Small interfaces**                              | A module offers one interface for each need, so nobody depends on operations they do not use. <br>For example, `menu` can read the stock but cannot reserve it                                                    |
| **No cycles**                                     | No module depends, even indirectly, on a module that depends on it.                                                                                                                                               |
| **Dependencies point to the stable modules**      | `inventory`, `capacity`, `payment` and `identity` depend on no other module. `assistant`, `kitchen`, `reporting` and `notification` can change freely, because nobody depends on them                             |
| **Dependency inversion towards external systems** | The domain defines a port, for example "send an email", and an adapter implements it.                                                                                                                             |
| **Dependency inversion between modules**          | The domain never uses another module directly. It defines a port for what it needs, and an adapter calls the public interface of the other module. <br>In tests a fake replaces the adapter.                      |
| **Events for side effects**                       | The module that publishes an event does not know who listens, so we can add a listener without changing it. <br>We use a direct call when the caller needs the answer, or when both changes must succeed together |
| **Login stays at the edge**                       | The security layer gives each request the user ID and the roles, so no module calls `identity` to know who the user is                                                                                            |

Next level: [Code](code.md) of a module.
