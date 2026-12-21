# 0019. Use PostgreSQL 18 with the Alpine image

- Status: accepted
- Date: 2026-12-21
- Categories: [#17 Database](../../tech-stack/03-data.md#17-database)

## Context

Order Up stores orders, stock, menus and accounts, and many customers and staff members change them at the same time.
We need a database, a version of it and a Docker image to run it.

- Data: orders, order lines, recipes and ingredients are linked to each other.
- Concurrency: two customers must never buy the same last portion ([ADR 0004](../adr/0004-concurrency-control.md)).
- Migrations: Flyway must support the version we choose.
- What matters most: reliable transactions, then little setup work and small images.

## Decision

We use PostgreSQL 18 with the official Alpine image, `postgres:18.7-alpine`.

- PostgreSQL, because it has reliable transactions and row locking, it fits linked data, and two team members already know it.
- Version 18, because Flyway does not support version 19 yet: both the release used by Spring Boot (12.11.0) and the latest one (13.15.0) stop at 18.
- The Alpine image, because it takes 441 MB on disk instead of 702 MB, and its only drawback for us is how it sorts text. (Almond, Zucchini, avocado instead of Almond, avocado, Zucchini)

## Alternatives considered

Database:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **PostgreSQL** | **Reliable transactions and row locking; free; ready Docker image; known by two team members** | **One more service to run** |
| MySQL or MariaDB | Similar, also free | Less strict SQL behavior by default |
| H2 (embedded) | No setup at all | Not meant for production; locks differently from a real database server |
| MongoDB | Flexible documents | Our data is relational; multi-document transactions are harder |

Version:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **18** | **Supported by Flyway; several fixes already released** | **Not the newest** |
| 19 | The newest | Not supported by Flyway yet; first release, no fixes yet |

Image:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Alpine** | **441 MB on disk** | **Sorts uppercase letters before lowercase ones, and accented letters last** |
| Debian (default) | Sorts text as people expect | 702 MB on disk |

## Consequences

- The backend saves the names of dishes and ingredients with a capital first letter, so that lists sorted by name look right. Names that start with an accented letter still come last.
- Integration tests use the same image as production ([TDR 0006](0006-testcontainers.md)).
- Changing to the Debian image later means exporting the data and importing it into a new database, because the two images sort text differently.
- Moving to version 19 needs Flyway to support it first, and a migration of the data.
