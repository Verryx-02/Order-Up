# Code

Code diagram, level 4 of the [C4 model](README.md): a zoom into each module of the [Components](components.md) page, with the types of its public package.

- We draw only what a module shows to the others: its interfaces, and the data and events they exchange. The inside of a module changes often, and the IDE can generate a drawing of it from the code.
- A diagram shows how the types connect. Parameters, fields and rules are in the code.
- `assistant`, `kitchen`, `notification` and `reporting` are not here, because they offer nothing to other modules.

How to read the diagrams:

- `<<interface>>` is what another module calls, with its operations. `<<record>>` is data that never changes. `<<event>>` is a record that a module publishes for whoever listens. `<<enumeration>>` is a fixed list of values.
- `<<sealed>>` is an interface with a fixed list of cases, for example "reserved" or "not enough".
- A dashed line with a triangle goes from a case to its sealed interface. A solid arrow means "uses".

Who calls each interface, and examples of how they work together, are in [Module interfaces](../miscellaneous/module-interfaces.md).

## inventory

Code: [`com.orderup.inventory`](../../backend/src/main/java/com/orderup/inventory/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class Ingredient {
        <<record>>
    }
    class IngredientCatalog {
        <<interface>>
        findAll()
    }
    class ReservationResult {
        <<sealed>>
    }
    class Reserved {
        <<record>>
    }
    class NotEnough {
        <<record>>
    }
    class Shortage {
        <<record>>
    }
    class StockLevels {
        <<interface>>
        available()
    }
    class StockReservations {
        <<interface>>
        reserve()
        consume()
        release()
    }
    class Unit {
        <<enumeration>>
    }

    Ingredient --> Unit
    IngredientCatalog --> Ingredient
    ReservationResult <|.. Reserved
    NotEnough --> Shortage
    ReservationResult <|.. NotEnough
    StockReservations --> ReservationResult
```

## capacity

Code: [`com.orderup.capacity`](../../backend/src/main/java/com/orderup/capacity/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class CapacityProblem {
        <<sealed>>
    }
    class SlotNotOffered {
        <<record>>
    }
    class SlotFull {
        <<record>>
    }
    class SlotClosed {
        <<record>>
    }
    class DishLimitExceeded {
        <<record>>
    }
    class CapacityReservations {
        <<interface>>
        reserve()
        release()
    }
    class CapacityResult {
        <<sealed>>
    }
    class Reserved {
        <<record>>
    }
    class NotReserved {
        <<record>>
    }
    class DishLimits {
        <<interface>>
        portionsLeft()
    }
    class ServicePeriod {
        <<record>>
    }
    class ServicePeriods {
        <<interface>>
        findById()
    }
    class CollectionSlot {
        <<record>>
    }

    CapacityProblem <|.. SlotNotOffered
    CapacityProblem <|.. SlotFull
    CapacityProblem <|.. SlotClosed
    CapacityProblem <|.. DishLimitExceeded
    CapacityReservations --> CapacityResult
    NotReserved --> CapacityProblem
    CapacityResult <|.. NotReserved
    CapacityResult <|.. Reserved
    CollectionSlot <-- Reserved
    ServicePeriods --> ServicePeriod
```

## menu

Code: [`com.orderup.menu`](../../backend/src/main/java/com/orderup/menu/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class Allergen {
        <<enumeration>>
    }
    class AllergenInfo {
        <<sealed>>
    }
    class Declared {
        <<record>>
    }
    class NotDeclared {
        <<record>>
    }
    class ChoiceProblem {
        <<sealed>>
    }
    class DishNotOnMenu {
        <<record>>
    }
    class OptionNotOffered {
        <<record>>
    }
    class OptionsNotCompatible {
        <<record>>
    }
    class ChoiceResult {
        <<sealed>>
    }
    class Valid {
        <<record>>
    }
    class Invalid {
        <<record>>
    }
    class Dish {
        <<record>>
    }
    class DishChoice {
        <<record>>
    }
    class DishChoiceChecker {
        <<interface>>
        check()
    }
    class DishOption {
        <<record>>
    }
    class DishPreparation {
        <<interface>>
        ingredientsPerPortion()
        markedUnavailable()
    }
    class MeatContent {
        <<enumeration>>
    }
    class MenuCatalog {
        <<interface>>
        findAll()
    }
    class OptionGroup {
        <<record>>
    }
    class PortionIngredients {
        <<record>>
    }
    class PricedDish {
        <<record>>
    }
    class PricedOption {
        <<record>>
    }
    class ServingTemperature {
        <<enumeration>>
    }
    class Spiciness {
        <<enumeration>>
    }

    Declared --> Allergen
    AllergenInfo <|.. Declared
    AllergenInfo <|.. NotDeclared
    ChoiceProblem <|.. DishNotOnMenu
    ChoiceProblem <|.. OptionNotOffered
    ChoiceProblem <|.. OptionsNotCompatible
    Valid --> PricedDish
    ChoiceResult <|.. Valid
    Invalid --> ChoiceProblem
    ChoiceResult <|.. Invalid
    Dish --> AllergenInfo
    Dish --> MeatContent
    Dish --> Spiciness
    Dish --> ServingTemperature
    Dish --> OptionGroup
    DishChoiceChecker --> ChoiceResult
    DishChoiceChecker --> DishChoice
    DishOption --> AllergenInfo
    DishOption --> MeatContent
    DishPreparation --> PortionIngredients
    DishPreparation --> DishChoice
    MenuCatalog --> Dish
    OptionGroup --> DishOption
    PortionIngredients --> DishChoice
    PricedDish --> PricedOption
```

## availability

Code: [`com.orderup.availability`](../../backend/src/main/java/com/orderup/availability/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class AvailabilityProblem {
        <<sealed>>
    }
    class ChoiceNotAllowed {
        <<record>>
    }
    class DishUnavailable {
        <<record>>
    }
    class NotEnoughPortions {
        <<record>>
    }
    class SlotNotOffered {
        <<record>>
    }
    class SlotFull {
        <<record>>
    }
    class SlotClosed {
        <<record>>
    }
    class AvailabilityResult {
        <<sealed>>
    }
    class Reserved {
        <<record>>
    }
    class NotReserved {
        <<record>>
    }
    class OrderReservationService {
        <<interface>>
        reserve()
        consume()
        release()
    }
    class PortionsLeft {
        <<interface>>
        of()
    }
    class DishChoice {
        <<from menu>>
    }

    ChoiceNotAllowed --> DishChoice
    AvailabilityProblem <|.. ChoiceNotAllowed
    AvailabilityProblem <|.. DishUnavailable
    NotEnoughPortions --> DishChoice
    AvailabilityProblem <|.. NotEnoughPortions
    AvailabilityProblem <|.. SlotNotOffered
    AvailabilityProblem <|.. SlotFull
    AvailabilityProblem <|.. SlotClosed
    AvailabilityResult <|.. Reserved
    NotReserved --> AvailabilityProblem
    AvailabilityResult <|.. NotReserved
    OrderReservationService --> AvailabilityResult
    OrderReservationService --> DishChoice
    PortionsLeft --> DishChoice
```

## payment

Code: [`com.orderup.payment`](../../backend/src/main/java/com/orderup/payment/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class OrderPayments {
        <<interface>>
        open()
        statusOf()
        cancel()
    }
    class PaymentStatus {
        <<enumeration>>
    }
    class PaymentSummaries {
        <<interface>>
        totalsOf()
    }
    class PaymentTotals {
        <<record>>
    }

    OrderPayments --> PaymentStatus
    PaymentSummaries --> PaymentTotals
```

## ordering

Code: [`com.orderup.ordering`](../../backend/src/main/java/com/orderup/ordering/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class CollectionEstimateChanged {
        <<event>>
    }
    class KitchenItem {
        <<record>>
    }
    class KitchenOrder {
        <<record>>
    }
    class KitchenOrders {
        <<interface>>
        onTheBoard()
        accept()
        reject()
        startPreparing()
        markReady()
        cancel()
    }
    class OrderReport {
        <<record>>
    }
    class OrderReports {
        <<interface>>
        ordersBetween()
    }
    class OrderState {
        <<enumeration>>
    }
    class OrderStateChanged {
        <<event>>
    }
    class StateChangeResult {
        <<sealed>>
    }
    class Changed {
        <<record>>
    }
    class NotAllowed {
        <<record>>
    }

    KitchenOrder --> OrderState
    KitchenOrder --> KitchenItem
    KitchenOrders --> KitchenOrder
    KitchenOrders --> StateChangeResult
    OrderReport --> OrderState
    OrderReports --> OrderReport
    OrderStateChanged --> OrderState
    StateChangeResult <|.. Changed
    NotAllowed --> OrderState
    StateChangeResult <|.. NotAllowed
```

## identity

Code: [`com.orderup.identity`](../../backend/src/main/java/com/orderup/identity/)

```mermaid
%%{init: {"class": {"hideEmptyMembersBox": true}}}%%
classDiagram
    direction LR
    class PasswordResetMail {
        <<record>>
    }
    class PasswordResetRequested {
        <<event>>
    }
    class PasswordResets {
        <<interface>>
        issue()
    }

    PasswordResets --> PasswordResetMail
```
