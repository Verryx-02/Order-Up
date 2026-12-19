# 0004. Concurrency control for orders, stock and capacity

- Status: accepted
- Date: 2026-12-13
- Categories: [#17 Database](../../tech-stack/03-data.md#17-database), [#18 Data access](../../tech-stack/03-data.md#18-data-access)

## Context

Order Up is highly concurrent. During a lunch or evening rush, several customers check out at the same time and several staff members update the same orders, tables and stock.

The requirements this comes from:

- Assignment: reserve ingredients and capacity together when an order is submitted, "preventing overselling during simultaneous purchases"; ingredients are shared across dishes.
- Assignment: handle failed or repeated payment confirmations; collection staff confirm handover once.
- Requirements: reservation, consumption and release of stock and capacity follow the order lifecycle.

ACID transactions alone are not enough. Under PostgreSQL's default isolation level, Read Committed, two transactions can read the same row, change it and both commit: each is atomic, but the second silently overwrites the first (a lost update). For stock this means two customers can both take the last portion.

What matters most: no overselling and no lost updates, with code the team can understand and test.

## Decision

We use a mix of measures, each where it fits:

| Measure | What it prevents | How it works | Where |
| --- | --- | --- | --- |
| Optimistic locking | Lost updates: two people editing the same record, the second save silently erasing the first | Each row has a version number (a `@Version` field in the entity). Every save checks that the version is still the one that was read and increments it. If someone else saved in between, the version no longer matches, the save fails, and the user reloads and retries. No row is locked while the user is editing. | Orders, order lines, table status |
| Pessimistic locking | Overselling: two checkouts both taking the last portion or the last slot place | At checkout, the transaction reads the needed stock and slot rows with `SELECT … FOR UPDATE`, which locks them. A second checkout touching the same rows waits until the first commits, then sees the updated quantities and is rejected if there is not enough left. | Stock and capacity reservation at checkout |
| Database constraints | Invalid data, whatever bug or race got past the code | PostgreSQL itself rejects any write that breaks a rule: unique keys (one handover per order, one payment per payment reference), foreign keys (no order line without its order), check constraints (reserved stock never above stock on hand). | Everywhere |
| Transaction boundaries | Half-done changes, such as stock reserved but the order not saved | A `@Transactional` service method runs all its reads and writes in one database transaction: either everything is saved or nothing is. The locks above last until that transaction ends. | Service layer of each module |

We use optimistic locking where conflicts are rare and a user can simply retry. We use row locks for the reservation because conflicts there are frequent during a rush and a failed checkout is costly. Constraints are the last line of defence, whatever the code does.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Transactions only (Read Committed) | No extra code | Lost updates and overselling |
| Serializable isolation everywhere | Correct without thinking about each case | Serialization failures under load; every transaction needs retry logic |
| Optimistic locking everywhere | No blocking; simple with JPA | Popular ingredients conflict constantly at rush, so many checkouts fail and retry |
| Pessimistic locking everywhere | Conflicts never reach the user | Blocking and deadlock risk on every update; slower |
| Atomic conditional update (`UPDATE … SET reserved = reserved + ? WHERE available >= ?`) | One statement, no explicit lock | Hard to apply to a whole cart of shared ingredients plus slot capacity at once |
| **Mix: optimistic locking, row locks for the reservation, constraints everywhere** | Each case gets the cheapest safe measure | Two mechanisms to understand; the reservation needs care |

## Consequences

- **Conflicts reach the clients**: When an optimistic-locking save fails, the backend throws an exception. A Spring exception handler turns it into an HTTP `409 Conflict` response from our REST API. The web and Android apps must handle that response: tell the user the data changed, reload it and let them try again.
- **Locks are taken in a fixed order**: A deadlock happens when two checkouts each lock one row the other one needs, so both wait forever (PostgreSQL then cancels one of them). To avoid it, every checkout locks its rows in the same order, for example ingredients by id, then the slot.
- **Locked transactions stay short**: Other checkouts wait while the rows are locked, so nothing slow runs inside that transaction: no calls to the LLM or to the payment simulator.
- **The reservation code gets extra attention**: It is the one place where overselling can happen, so it is written explicitly rather than left to code Hibernate generates on its own: either a hand-written SQL query with `FOR UPDATE`, or a repository method marked with JPA's `@Lock`, which makes Hibernate add `FOR UPDATE`. It is reviewed in pull requests with this in mind.
- **Duplicate payment confirmations are rejected by the database**: A unique constraint on the payment reference means that if the same confirmation arrives twice, the second insert fails and the payment is applied only once.
- **Concurrency is tested on a real PostgreSQL**: An embedded database such as H2 locks differently, so tests run against PostgreSQL and include simultaneous checkouts competing for the last portion.
- **We are tied to PostgreSQL in practice**: `SELECT … FOR UPDATE`, the constraints and the JPA mappings depend on how PostgreSQL behaves. Even with the hexagonal ports, replacing the database would mean rewriting and retesting this part, not only swapping an adapter.
