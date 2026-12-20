# 0006. Run integration tests against real services with Testcontainers

- Status: accepted
- Date: 2026-12-12
- Categories: [#36 Integration tests](../../tech-stack/06-testing-and-quality.md#36-integration-tests)

## Context

The shared requirements ask for independent, repeatable integration tests of persistence and component interfaces, including failure cases, concurrent operations and account recovery.

Our situation:

- production uses PostgreSQL, and concurrent stock reservations depend on its locking;
- account recovery emails a time-limited link, and a local test mailbox is enough to test it.

What matters most in the choice:

- tests that fail when production would fail;
- tests independent of each other and of leftover data.

## Decision

We run integration tests with Testcontainers, version managed by Spring Boot.  
Each test run starts a real PostgreSQL and a Mailpit mailbox in Docker, so the tests use the same database engine, and the same locking, as production.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Testcontainers** | **Real PostgreSQL and Mailpit in Docker; same database as production** | **Needs Docker; slower start** |
| In-memory database (H2) | Fast; no Docker | Behaves differently from PostgreSQL, especially in locking, which gives false confidence |
| One shared test database | Simple | Tests interfere with each other and depend on leftover data |

## Consequences

- Docker must run on every developer machine and on the CI runner, and starting the containers adds seconds to each run.
