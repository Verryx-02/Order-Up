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

We use PostgreSQL 18 with the official Alpine image, `postgres:18.7-alpine`, and ICU to sort text.

- PostgreSQL, because it has reliable transactions and row locking, it fits linked data, and two team members already know it.
- Version 18, because Flyway does not support version 19 yet: both the release used by Spring Boot (12.11.0) and the latest one (13.15.0) stop at 18.
- The Alpine image, because it takes 441 MB on disk instead of 702 MB.
- ICU, a library that sorts text by the rules of a language, because the default sorting of the Alpine image puts lowercase and accented names last. The image already includes it.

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
| **Alpine** | **441 MB on disk** | **Needs one setting to sort text as people expect** |
| Debian (default) | Sorts text as people expect | 702 MB on disk |

Sorting of text:

| Option | Example | Advantages | Disadvantages |
| --- | --- | --- | --- |
| **ICU, set for the whole database** | **Almond, Àncora, avocado, Zucchini** | **Every list is sorted correctly, without thinking about it** | **Chosen when the database is created; slower to sort, but not noticeable for us: 0.18 ms instead of 0.13 ms for 200 names** |
| ICU, set on single columns | Almond, Àncora, avocado, Zucchini | Can be added later | Easy to forget on a new column |
| A second column with a simplified name, without capital letters and accents | Almond, Àncora, avocado, Zucchini | Fastest to sort | One more column for each name, to keep updated |
| Default of the Alpine image | Almond, Zucchini, avocado, Àncora | No setting | Lowercase and accented names come last |

## Consequences

- Every database is created with `POSTGRES_INITDB_ARGS: "--locale-provider=icu --icu-locale=en"`: on our computers, in the tests and in production.
- A database created without this setting must be created again.
- A new version of the image can include a new version of ICU. PostgreSQL then shows a warning, and we rebuild the indexes with `REINDEX`.
- Integration tests use the same image as production ([TDR 0006](0006-testcontainers.md)).
- Changing to the Debian image later means exporting the data and importing it into a new database, because the two images can sort text differently.
- Moving to version 19 needs Flyway to support it first, and a migration of the data.
