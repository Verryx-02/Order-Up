# Module interfaces

The public interfaces of the backend modules, and how they connect.

This page explains what the code offers. The level 4 diagrams of the [C4 model](../architecture/README.md) are in [Code](../architecture/code.md).

We draw only the public interfaces and the data they exchange: they are the contract between modules, so they change rarely.
We do not draw the inside of a module: those classes change often, so a drawing would soon be wrong, and the IDE can generate one from the code.

- **Defined**: [`inventory`](#inventory), [`capacity`](#capacity), [`menu`](#menu), [`availability`](#availability), [`payment`](#payment), [`ordering`](#ordering) and [`identity`](#identity). This page shows only their interfaces, records and enums.
- **Not defined yet**: online payment, because the team still has to decide about it. `payment` covers only payment on collection.
- **Nothing to define**: `assistant`, `kitchen`, `reporting` and `notification` offer nothing to other modules.

The rules of each method, such as what it rejects, are in the comments of the code.

## Who calls what

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
flowchart LR
    reporting["reporting"]:::caller
    kitchen["kitchen"]:::caller
    assistant["assistant"]:::caller

    subgraph ordering
        KitchenOrders
        OrderReports
    end

    subgraph availability
        OrderReservationService
        PortionsLeft
    end
    subgraph menu
        DishPreparation
        DishChoiceChecker
        MenuCatalog
    end
    subgraph capacity
        ServicePeriods
        CapacityReservations
        DishLimits
    end
    subgraph inventory
        StockReservations
        StockLevels
        IngredientCatalog
    end
    subgraph payment
        OrderPayments
        PaymentSummaries
    end

    kitchen --> KitchenOrders
    reporting --> OrderReports
    reporting --> PaymentSummaries
    reporting --> ServicePeriods
    availability --> CapacityReservations
    availability --> DishLimits
    availability --> StockReservations
    availability --> StockLevels
    availability --> DishPreparation
    ordering --> OrderPayments
    ordering --> OrderReservationService
    ordering --> DishChoiceChecker
    assistant --> PortionsLeft
    assistant --> DishChoiceChecker
    assistant --> MenuCatalog
    menu --> IngredientCatalog

    classDef default fill:#85BBF0,stroke:#5D82A8,color:#000000
    classDef caller fill:#2E73B8,stroke:#1F5082,color:#FFFFFF
    style ordering fill:none,stroke:#6B6B6B
    style availability fill:none,stroke:#6B6B6B
    style menu fill:none,stroke:#6B6B6B
    style capacity fill:none,stroke:#6B6B6B
    style inventory fill:none,stroke:#6B6B6B
    style payment fill:none,stroke:#6B6B6B
```

- A light box is a public interface, inside the module that offers it. A dark box is a module that only calls.
- An arrow means "calls". The callers are not written yet, so the arrows show who each interface is for.
- When an arrow starts from the border of a module, the whole module is the caller.
- Each interface serves one need. For example, `assistant` can read the portions left but cannot reserve them.

`notification` works differently: it mostly listens to events.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
flowchart LR
    notification["notification"]:::caller

    subgraph ordering
        OrderStateChanged["OrderStateChanged<br>(event)"]
        CollectionEstimateChanged["CollectionEstimateChanged<br>(event)"]
    end
    subgraph identity
        PasswordResetRequested["PasswordResetRequested<br>(event)"]
        PasswordResets
    end

    notification -.-> OrderStateChanged
    notification -.-> CollectionEstimateChanged
    notification -.-> PasswordResetRequested
    notification --> PasswordResets

    classDef default fill:#85BBF0,stroke:#5D82A8,color:#000000
    classDef caller fill:#2E73B8,stroke:#1F5082,color:#FFFFFF
    style ordering fill:none,stroke:#6B6B6B
    style identity fill:none,stroke:#6B6B6B
```

- A dashed arrow means "listens to". The module that publishes the event does not know who listens.

## How a call crosses two modules

This is the [hexagonal architecture](../decisions/adr/0002-hexagonal-architecture.md), with the call from `ordering` to `availability` as the example.
Only `OrderReservationService` exists. The dashed boxes are not written yet, and their names are examples.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
flowchart LR
    subgraph ordering["ordering"]
        subgraph core["core"]
            OrderService["OrderService"]:::example
            OrderReservation["OrderReservation<br>(interface)"]:::example
        end
        AvailabilityAdapter["AvailabilityAdapter"]:::example
    end
    subgraph availability["availability"]
        OrderReservationService["OrderReservationService<br>(public interface)"]:::real
        AvailabilityService["AvailabilityService<br>(hidden)"]:::example
    end

    OrderService -->|uses| OrderReservation
    AvailabilityAdapter -.->|implements| OrderReservation
    AvailabilityAdapter -->|calls| OrderReservationService
    AvailabilityService -.->|implements| OrderReservationService

    classDef real fill:#85BBF0,stroke:#5D82A8,color:#000000
    classDef example fill:#FFFFFF,stroke:#6B6B6B,color:#000000,stroke-dasharray:5 5
    style ordering fill:none,stroke:#6B6B6B
    style availability fill:none,stroke:#6B6B6B
    style core fill:none,stroke:#6B6B6B
```

- The core of `ordering` knows only its own interfaces. Only `AvailabilityAdapter` knows that `availability` exists.
- In the tests of `OrderService`, a fake replaces the adapter.
- `availability` shows the others only its interfaces. `AvailabilityService` stays hidden and can change freely.

## How to read the class diagrams

- `<<interface>>` is what another module calls. `<<record>>` is data that never changes. `<<enumeration>>` is a fixed list of values.
- `<<sealed>>` is an interface with a fixed list of cases, for example "reserved" or "not enough". A `switch` must handle all of them.
- A dashed line with a triangle goes from a case to its sealed interface. In the code the case is written inside it, for example `ReservationResult.NotEnough`.
- A solid arrow means "uses": the type appears in a parameter, in a result or in a field.
- A `Long` in a map or a set is always an ID.

## inventory

Code: [`com.orderup.inventory`](../../backend/src/main/java/com/orderup/inventory/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class StockLevels {
        <<interface>>
        available(Set~Long~ ingredientIds) Map~Long, BigDecimal~
    }
    class IngredientCatalog {
        <<interface>>
        findAll() List~Ingredient~
    }
    class Ingredient {
        <<record>>
        long id
        String name
        Unit unit
    }
    class Unit {
        <<enumeration>>
        GRAM
        MILLILITER
        PIECE
    }
    class StockReservations {
        <<interface>>
        reserve(long orderId, Map~Long, BigDecimal~ quantities) ReservationResult
        consume(long orderId) void
        release(long orderId) void
    }
    class ReservationResult {
        <<sealed>>
    }
    class Reserved {
        <<record>>
    }
    class NotEnough {
        <<record>>
        List~Shortage~ shortages
    }
    class Shortage {
        <<record>>
        long ingredientId
        BigDecimal requested
        BigDecimal available
    }

    IngredientCatalog --> Ingredient
    Ingredient --> Unit
    StockReservations --> ReservationResult
    ReservationResult <|.. Reserved
    ReservationResult <|.. NotEnough
    NotEnough --> Shortage
```

## capacity

Code: [`com.orderup.capacity`](../../backend/src/main/java/com/orderup/capacity/)

What the others read:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class DishLimits {
        <<interface>>
        portionsLeft(Set~Long~ dishIds) Map~Long, Integer~
    }
    class ServicePeriods {
        <<interface>>
        findById(long id) Optional~ServicePeriod~
    }
    class ServicePeriod {
        <<record>>
        long id
        Instant start
        Instant end
    }

    ServicePeriods --> ServicePeriod
```

Reserving a place in a slot and the limited dishes. There is no `consume`, unlike in `inventory`: when preparation starts, the place and the portions simply stay taken.

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class CapacityReservations {
        <<interface>>
        reserve(long orderId, long slotId, Map~Long, Integer~ portions) CapacityResult
        release(long orderId) void
    }
    class CapacityResult {
        <<sealed>>
    }
    class Reserved {
        <<record>>
        CollectionSlot slot
    }
    class CollectionSlot {
        <<record>>
        long id
        Instant start
        Instant end
    }
    class NotReserved {
        <<record>>
        List~CapacityProblem~ problems
    }

    CapacityReservations --> CapacityResult
    CapacityResult <|.. Reserved
    CapacityResult <|.. NotReserved
    Reserved --> CollectionSlot
```

The problems that `NotReserved` can contain:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class CapacityProblem {
        <<sealed>>
    }
    class SlotNotOffered {
        <<record>>
        long slotId
    }
    class SlotFull {
        <<record>>
        long slotId
    }
    class SlotClosed {
        <<record>>
        long slotId
    }
    class DishLimitExceeded {
        <<record>>
        long dishId
        int requested
        int left
    }

    CapacityProblem <|.. SlotNotOffered
    CapacityProblem <|.. SlotFull
    CapacityProblem <|.. SlotClosed
    CapacityProblem <|.. DishLimitExceeded
```

## menu

Code: [`com.orderup.menu`](../../backend/src/main/java/com/orderup/menu/)

Reading the dishes:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class MenuCatalog {
        <<interface>>
        findAll() List~Dish~
    }
    class Dish {
        <<record>>
        long id
        String category
        String name
        String description
        BigDecimal price
        List~String~ ingredients
        AllergenInfo allergens
        MeatContent meat
        Spiciness spiciness
        ServingTemperature temperature
        List~OptionGroup~ optionGroups
    }
    class OptionGroup {
        <<record>>
        long id
        String name
        Integer maxChoices
        String defaultName
        List~DishOption~ options
    }
    class DishOption {
        <<record>>
        long id
        String name
        BigDecimal priceDifference
        AllergenInfo addedAllergens
        MeatContent addedMeat
    }
    class AllergenInfo {
        <<sealed>>
    }
    class Declared {
        <<record>>
        Set~Allergen~ allergens
    }
    class NotDeclared {
        <<record>>
    }
    class Allergen {
        <<enumeration>>
        GLUTEN
        MILK
        ... 14 in total
    }

    MenuCatalog --> Dish
    Dish --> OptionGroup
    OptionGroup --> DishOption
    Dish --> AllergenInfo
    DishOption --> AllergenInfo
    AllergenInfo <|.. Declared
    AllergenInfo <|.. NotDeclared
    Declared --> Allergen
```

The fixed values that describe a dish, so that `assistant` can answer preferences ([ADR 0006](../decisions/adr/0006-assistant-proposes-backend-validates.md)):

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class MeatContent {
        <<enumeration>>
        MEAT_FREE
        CONTAINS_MEAT
        NOT_DECLARED
    }
    class Spiciness {
        <<enumeration>>
        NOT_SPICY
        MILD
        HOT
        NOT_DECLARED
    }
    class ServingTemperature {
        <<enumeration>>
        WARM
        COLD
        NOT_DECLARED
    }
```

Checking a choice, which is a dish with the options that the customer chose:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class DishChoiceChecker {
        <<interface>>
        check(DishChoice choice) ChoiceResult
    }
    class DishChoice {
        <<record>>
        long dishId
        Set~Long~ optionIds
    }
    class ChoiceResult {
        <<sealed>>
    }
    class Valid {
        <<record>>
        PricedDish dish
    }
    class PricedDish {
        <<record>>
        long dishId
        String name
        BigDecimal basePrice
        List~PricedOption~ options
        price() BigDecimal
    }
    class PricedOption {
        <<record>>
        long optionId
        String name
        BigDecimal priceDifference
    }
    class Invalid {
        <<record>>
        List~ChoiceProblem~ problems
    }

    DishChoiceChecker --> DishChoice
    DishChoiceChecker --> ChoiceResult
    ChoiceResult <|.. Valid
    ChoiceResult <|.. Invalid
    Valid --> PricedDish
    PricedDish --> PricedOption
```

The problems that `Invalid` can contain:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class ChoiceProblem {
        <<sealed>>
    }
    class DishNotOnMenu {
        <<record>>
        long dishId
    }
    class OptionNotOffered {
        <<record>>
        long optionId
    }
    class OptionsNotCompatible {
        <<record>>
        Set~Long~ optionIds
    }

    ChoiceProblem <|.. DishNotOnMenu
    ChoiceProblem <|.. OptionNotOffered
    ChoiceProblem <|.. OptionsNotCompatible
```

Reading what the kitchen needs:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class DishPreparation {
        <<interface>>
        ingredientsPerPortion(Set~DishChoice~ choices) PortionIngredients
        markedUnavailable(Set~Long~ dishIds) Set~Long~
    }
    class DishChoice {
        <<record>>
        long dishId
        Set~Long~ optionIds
    }
    class PortionIngredients {
        <<record>>
        Map#lt;DishChoice, Map#lt;Long, BigDecimal#gt;#gt; byChoice
        Set~DishChoice~ notAllowed
    }

    DishPreparation --> DishChoice
    DishPreparation --> PortionIngredients
```

## availability

Code: [`com.orderup.availability`](../../backend/src/main/java/com/orderup/availability/)

`DishChoice` belongs to `menu`. It is the only type of another module that appears here.

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class PortionsLeft {
        <<interface>>
        of(Set~DishChoice~ choices) Map~DishChoice, Integer~
    }
    class OrderReservationService {
        <<interface>>
        reserve(long orderId, long slotId, Map~DishChoice, Integer~ portions) AvailabilityResult
        consume(long orderId) void
        release(long orderId) void
    }
    class DishChoice {
        <<record>>
        long dishId
        Set~Long~ optionIds
    }
    class AvailabilityResult {
        <<sealed>>
    }
    class Reserved {
        <<record>>
        Instant collectionStart
        Instant collectionEnd
    }
    class NotReserved {
        <<record>>
        List~AvailabilityProblem~ problems
    }

    PortionsLeft --> DishChoice
    OrderReservationService --> DishChoice
    OrderReservationService --> AvailabilityResult
    AvailabilityResult <|.. Reserved
    AvailabilityResult <|.. NotReserved
```

The problems that `NotReserved` can contain:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class AvailabilityProblem {
        <<sealed>>
    }
    class ChoiceNotAllowed {
        <<record>>
        DishChoice choice
    }
    class DishUnavailable {
        <<record>>
        long dishId
    }
    class NotEnoughPortions {
        <<record>>
        DishChoice choice
        int requested
        int left
    }
    class SlotNotOffered {
        <<record>>
        long slotId
    }
    class SlotFull {
        <<record>>
        long slotId
    }
    class SlotClosed {
        <<record>>
        long slotId
    }

    AvailabilityProblem <|.. ChoiceNotAllowed
    AvailabilityProblem <|.. DishUnavailable
    AvailabilityProblem <|.. NotEnoughPortions
    AvailabilityProblem <|.. SlotNotOffered
    AvailabilityProblem <|.. SlotFull
    AvailabilityProblem <|.. SlotClosed
```

They speak of dishes and slots, never of ingredients: `availability` translates a `Shortage` of `inventory` into `NotEnoughPortions`.

## payment

Code: [`com.orderup.payment`](../../backend/src/main/java/com/orderup/payment/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class OrderPayments {
        <<interface>>
        open(long orderId, BigDecimal amount) void
        statusOf(long orderId) PaymentStatus
        cancel(long orderId) void
    }
    class PaymentStatus {
        <<enumeration>>
        UNPAID
        PAID
        CANCELLED
        REFUNDED
    }
    class PaymentSummaries {
        <<interface>>
        totalsOf(Set~Long~ orderIds) PaymentTotals
    }
    class PaymentTotals {
        <<record>>
        BigDecimal paid
        BigDecimal refunded
        BigDecimal unpaid
    }

    OrderPayments --> PaymentStatus
    PaymentSummaries --> PaymentTotals
```

No method records a payment, because no module does it: collection staff do, through REST.

## ordering

Code: [`com.orderup.ordering`](../../backend/src/main/java/com/orderup/ordering/)

For the kitchen board:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class KitchenOrders {
        <<interface>>
        onTheBoard() List~KitchenOrder~
        accept(long orderId) StateChangeResult
        reject(long orderId, String reason) StateChangeResult
        startPreparing(long orderId) StateChangeResult
        markReady(long orderId) StateChangeResult
        cancel(long orderId, String reason) StateChangeResult
    }
    class KitchenOrder {
        <<record>>
        long id
        String reference
        OrderState state
        Instant collectionStart
        Instant collectionEnd
        List~KitchenItem~ items
    }
    class KitchenItem {
        <<record>>
        String dish
        List~String~ options
        int portions
    }
    class StateChangeResult {
        <<sealed>>
    }
    class Changed {
        <<record>>
    }
    class NotAllowed {
        <<record>>
        OrderState current
    }

    KitchenOrders --> KitchenOrder
    KitchenOrder --> KitchenItem
    KitchenOrders --> StateChangeResult
    StateChangeResult <|.. Changed
    StateChangeResult <|.. NotAllowed
```

For the summary of a service period, and the events for the notifications:

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class OrderReports {
        <<interface>>
        ordersBetween(Instant from, Instant to) List~OrderReport~
    }
    class OrderReport {
        <<record>>
        long orderId
        String reference
        OrderState state
        BigDecimal total
        String reason
        Map~OrderState, Instant~ reachedAt
    }
    class OrderStateChanged {
        <<event>>
        long orderId
        String reference
        long customerId
        OrderState newState
        String reason
        Instant changedAt
    }
    class CollectionEstimateChanged {
        <<event>>
        long orderId
        String reference
        long customerId
        Instant newEstimate
        Instant changedAt
    }

    OrderReports --> OrderReport
```

The states of an order. Who can make each change is in the comment of `OrderState`:

```mermaid
stateDiagram-v2
    direction LR
    [*] --> SUBMITTED
    SUBMITTED --> ACCEPTED
    SUBMITTED --> REJECTED
    SUBMITTED --> CANCELLED
    ACCEPTED --> PREPARING
    ACCEPTED --> CANCELLED
    PREPARING --> READY
    PREPARING --> CANCELLED
    READY --> COLLECTED
    READY --> NOT_COLLECTED
```

## identity

Code: [`com.orderup.identity`](../../backend/src/main/java/com/orderup/identity/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    class PasswordResets {
        <<interface>>
        issue(long userId) Optional~PasswordResetMail~
    }
    class PasswordResetMail {
        <<record>>
        String email
        String token
        Instant validUntil
    }
    class PasswordResetRequested {
        <<event>>
        long userId
    }

    PasswordResets --> PasswordResetMail
```

The event has only the user ID, because every event is saved as readable text in the database. `notification` asks for the token right before it sends the email:

```mermaid
sequenceDiagram
    participant I as identity
    participant N as notification
    participant M as email server

    I-->>N: PasswordResetRequested (user ID)
    N->>I: PasswordResets.issue
    Note over I: Creates the token,<br/>stores only its hash
    I-->>N: PasswordResetMail
    N->>M: email with the link
```

## Example: reserving at checkout

What the interfaces ask of the code that we still have to write.
In the second case there is enough food, but the slot is full.

```mermaid
sequenceDiagram
    participant O as ordering
    participant A as availability
    participant M as menu
    participant I as inventory
    participant C as capacity

    Note over O: Starts a transaction and<br/>saves the order to get its ID
    O->>A: OrderReservationService.reserve
    A->>M: DishPreparation (both methods)
    M-->>A: ingredients, every choice allowed,<br/>no dish unavailable
    A->>I: StockReservations.reserve
    I-->>A: Reserved
    A->>C: CapacityReservations.reserve

    alt The slot has a place
        C-->>A: Reserved
        A-->>O: Reserved
        Note over O: Commits
    else The slot is full
        C-->>A: NotReserved (SlotFull)
        A->>I: StockReservations.release
        A-->>O: NotReserved (SlotFull)
        Note over O: Rolls back:<br/>the order is not saved
    end
```

- A solid arrow is a call, a dashed arrow is the answer. `alt` shows two possible endings.
- Everything runs in the transaction of `ordering`. A "no" is a result and not an exception, so it does not undo the transaction: `availability` must release what succeeded, and `ordering` must roll back.
- `availability` always asks `inventory` first and `capacity` second, so two checkouts never wait for each other forever ([ADR 0004](../decisions/adr/0004-concurrency-control.md)). It asks both even if the first says no, so the customer sees every problem at once.
