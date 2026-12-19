# 0002. Hexagonal architecture inside every module

- Status: accepted
- Date: 2026-12-12
- Categories: [#9.b Code architecture](../../tech-stack/02-backend.md#9b-code-architecture)

## Context

Almost every module has real business rules: order states and payment expiry in ordering; slot capacity and dish limits in capacity; reserve, consume and release of shared ingredients in inventory; ... .

What matters most is testing business rules quickly and in isolation, as the shared requirements ask, with one structure the team can learn and tools can check.

## Decision

We use **hexagonal architecture (ports and adapters) in every module**

## Alternatives considered

| Option | Advantages | Disadvantages |
| ------ | ---------- | ------------- |
| **Hexagonal (ports and adapters)** | Decoupling between business logic and implementation (core logic is plain Java, so can be unit-tested independently from frameworks or a database); Ease of expandability | More files per feature (port, adapter, separate JPA entity, mapper); Adapters need their own integration tests |
| Layered (controller → service → repository) | Fewest files; Familiar | Logic get mixed with the implementation; Nothing stops layers from leaking into each other |

## Consequences

- **More code per feature**: Each feature needs ports, adapters, and mapping between domain objects and JPA entities.
- **The structure must be enforced**: ArchUnit rules check from day one that the domain does not depend on external framework or services.
- **New entry points are cheap**: The menu assistant (LLM) or a scheduled job calls the same inbound ports as the REST API, so business logic is not duplicated.
- **Later changes**: Replacing a technology, such as the database or the payment provider, only touches the matching adapter.
