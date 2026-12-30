# Module: `menu`

- Owner: @Verryx-02
- Status: draft

## Responsibility

The dishes that customers can order, with their options, prices and allergens.
It also decides which options can be chosen together, so that the menu page, the cart and the assistant all get the same answer.

## Hexagon

```mermaid
flowchart LR
    subgraph in["Driving side (who calls us)"]
        rest["REST controller"]
        others["ordering, assistant"]
    end

    subgraph hex["menu"]
        inport["DishChoiceChecker, MenuCatalog"]
        domain["Rules on the options"]
        outport["DishRepository, DishIngredients"]
    end

    subgraph out["Driven side (what we call)"]
        jpa["JPA adapter"]
        sample["Sample ingredients"]
    end

    rest --> inport
    others --> inport
    inport --> domain
    domain --> outport
    jpa -. implements .-> outport
    sample -. implements .-> outport
```

## Incoming ports (what the module offers)

| Port | Operation | Used by |
| --- | --- | --- |
| `DishChoiceChecker` | `check(choice)`: the price, or everything that is wrong | `ordering`, `assistant` |
| `MenuCatalog` | `findAll()` | REST, `assistant` |
| `DishPreparation` | Not implemented yet (#40, #52) | `availability` |

For the web app:

| Request | Answer |
| --- | --- |
| `GET /menu` | The dishes by category |
| `GET /menu/dishes/{id}?option=1&option=2` | One dish, with the price, the allergens and the meat of this choice, or its problems |

Both are open to everybody, also without login.
A choice that is not allowed is a normal answer with the problems, not an error.

## Outgoing ports (what the module needs)

| Port | Operation | Implemented by |
| --- | --- | --- |
| `DishRepository` | `findAll()`, `findById(id)` | JPA adapter (PostgreSQL) |
| `DishIngredients` | `namesOf(dishIds)` | A fixed list for the sample menu, until the recipes are in the database (#40) |

## Domain

| Entity or value | Key rules |
| --- | --- |
| `Dish` | It can always be ordered as it is, without options |
| `OptionGroup` | Every option is in a group. The group can have a maximum number of choices, and it is never mandatory |
| `DishOption` | It changes the price: more, less or nothing. It never removes an allergen |
| `AllergenInfo` | "Not declared" is different from "no allergens" |
| A dish with its options | Its allergens are those of the dish and of every chosen option. If one of them is not declared, the whole choice is not declared. The same goes for meat, unless we already know that there is some |

## Events

None.

## Open questions

None.
