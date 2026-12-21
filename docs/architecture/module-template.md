# Module: `module-name`

- Owner: @github-user
- Status: draft

Copy this file to `docs/architecture/modules/module-name.md` and fill it in.
Keep it short: the [Component diagram](components.md) page already says what the module is for.

## Responsibility

One or two sentences, copied from the Components page and refined.

## Hexagon

```mermaid
flowchart LR
    subgraph in["Driving side (who calls us)"]
        rest["REST controller"]
        other["Other module"]
    end

    subgraph hex["module-name"]
        inport["Incoming port: ExampleUseCase"]
        domain["Domain: entities and rules"]
        outport["Outgoing port: ExampleRepository"]
    end

    subgraph out["Driven side (what we call)"]
        dbAdapter["JPA adapter"]
        extAdapter["External system adapter"]
        modAdapter["Adapter to another module"]
    end

    rest --> inport
    other --> inport
    inport --> domain
    domain --> outport
    dbAdapter -. implements .-> outport
    extAdapter -. implements .-> outport
    modAdapter -. implements .-> outport
```

Adapters depend on ports, never the other way round.
The domain does not use other modules directly: it goes through an outgoing port, like for external systems.

## Incoming ports (what the module offers)

| Port | Operation | Used by |
| --- | --- | --- |
| `ExampleUseCase` | `doSomething(input): result` | REST, `other-module` |

## Outgoing ports (what the module needs)

| Port | Operation | Implemented by |
| --- | --- | --- |
| `ExampleRepository` | `save(entity)`, `findById(id)` | JPA adapter (PostgreSQL) |
| `ExampleNeed` | `doWhatWeNeed(input): result` | Adapter that calls `other-module` |

## Domain

| Entity or value | Key rules |
| --- | --- |
| `Example` | What must always be true |

## Events

| Event | Published or consumed | Meaning |
| --- | --- | --- |
| `ExampleHappened` | Published | What happened |

## Open questions

- [ ] ...
