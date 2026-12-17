# 0001. Modular monolith as the system architecture

- Status: accepted
- Date: 2026-12-12
- Categories: [#9.a System architecture](../../tech-stack/02-backend.md#9a-system-architecture)

## Context

One backend serves the web and Android clients of Order Up ([assignment](../../assignment/order-up.md)). The shared requirements ask for "clear component responsibilities, interfaces, and data ownership". 

What matters most is simplicity and maintainability for a small team.

## Decision

We build the backend of Order Up as a **modular monolith**: one application, one deployment and one database, split into business modules (for example ordering, inventory, menu and identity). Each module owns its logic and its data and is reached by other modules only through its public API.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Monolith | One deployable; Simplest start | Features boundaries erode over time; The system scale as one unit |
| **Modular monolith (chosen)** | One deployable; Clearer feature boundaries; "Easy" to evolve into microservices | Module boundaries must be enforced; The system scales as one unit |
| Microservices | Each service deploys and scales on its own | Hard to get right at first; Many containers, pipelines and network failures |

## Consequences

- **Boundaries must be enforced**: "Continuous" checks to guarantee module boundaries integrity.
- **No fault isolation**: The application is still one process: a crash, a memory leak or an exhausted database connection pool in one module affects the whole application.
- **Scaling is all or nothing**: The whole backend is scaled as one unit. The backend must therefore be stateless, and anything that runs in the background must be safe when several copies run it at once.
- **Testing and delivery stay simple**: The backend has one build, one container image and one pipeline. Reservation logic can be tested as a single transaction, including concurrent orders, against one database.
- **Later changes**: If a module ever needs to scale or deploy on its own, it can be extracted along its existing boundary. That change would be recorded in a new ADR replacing this one.
