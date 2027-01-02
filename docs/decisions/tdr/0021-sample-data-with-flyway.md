# 0021. Load the sample data with Flyway, from its own folder

- Status: accepted
- Date: 2026-12-29
- Categories: [#19 Schema migrations](../../tech-stack/03-data.md#19-schema-migrations)

## Context

A new database has tables but no dishes. Order Up starts with a sample menu, also in production, and later with sample ingredients, recipes and service hours.
We need a way to put this data in every database: on our computers, in the pipeline and on the production PC.

What matters most:

- The data is loaded once, and never overwrites what the manager changes or deletes.
- New sample data can reach a database that already has users and orders.
- Nobody has to do anything by hand, because the production PC will install new versions by itself ([TDR 0014](0014-pull-based-deployment-blue-green.md)).
- A test sees only the data that it creates.

## Decision

We write the sample data as Flyway migrations in their own folder, `db/sample`, next to `db/migration`.

- Flyway, because it remembers in each database which files it has already run, and lets only one backend at a time run them.
- A separate folder, because the backend reads both folders and the tests read only `db/migration`.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Flyway, folder `db/sample`** | **Runs once for each database; adds new data to a database in use; no code to write; the tests leave it out** | **After the merge a file never changes, so a mistake needs a new file** |
| Flyway, together with the tables in `db/migration` | No setting | Every test starts with the sample data, and can break when it changes |
| Java code that loads the data if the tables are empty | Can read a JSON file | The sample comes back if the manager deletes everything; new sample data never reaches a menu that is not empty |
| A ready-made copy of the database | Simple the first time | Using it again deletes users and orders |
| A script to run by hand | The file can change at any time | Someone must remember it on every computer |

## Consequences

- To correct a mistake we add a new file, which changes a row only if it still has the old value. What the manager changed stays.
- Rows find each other by name, for example a recipe and its dish, because the database chooses the IDs.
- SQL sends no events between modules. A module that keeps a copy or a count of this data must build it after the load.
- A file that ran at least once must stay in `db/sample`: without it, Flyway stops the backend as soon as there is a newer migration.
- A restaurant that wants to start with an empty menu removes the folder from `spring.flyway.locations` before the first start.
