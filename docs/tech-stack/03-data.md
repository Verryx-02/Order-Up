# Data

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**                  | **What it means for Order Up**                                                                                           | **Required by** | **Tool**                        |
| ------ | ----------------------------- | ------------------------------------------------------------------------------------------------------------------------ | --------------- | ------------------------------- |
| **17** | Database                      | Stores users, menu, recipes, stock, orders and payments. Must stop two simultaneous orders from taking the last portion. | A               | PostgreSQL                      |
| **18** | Data access                   | How the Java code reads and writes the database: queries generated from objects, or SQL you write.                       | P               |                                 |
| **19** | Schema migrations             | Versioned scripts that change the tables the same way everywhere. Migrations and rollback must be documented.            | S               |                                 |
| **20** | Photo storage                 | Where dish photos live. Every backend copy must see the same files.                                                      | A               | S3-compatible storage container |
| **21** | Data persistence and recovery | Keeping data when a container is replaced, and a documented way to recover after a failure or a bad release.             | S               |                                 |

## 17. Database

| Option           | Advantages                                                                                                                                          | Disadvantages                                                                                              |
| ---------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| PostgreSQL       | Reliable transactions and row locking (`SELECT … FOR UPDATE`) against overselling; free; ready Docker image for tests, most used and well supported |                                                                                                            |
| MySQL or MariaDB | Similar, also free                                                                                                                                  | Less strict SQL behaviour by default                                                                       |
| H2 (embedded)    | No set-up at all                                                                                                                                    | Not meant for production; behaves differently from a real database server                                  |
| MongoDB          | Flexible documents                                                                                                                                  | The data is relational (orders, order lines, recipes, ingredients); multi-document transactions are harder |

## 18. Data access

| Option                      | Advantages                                                                                                  | Disadvantages                                                                                      |
| --------------------------- | ----------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| Spring Data JPA (Hibernate) | Little code for create/read/update/delete; standard in Spring tutorials; optimistic locking with `@Version` | Generated queries can surprise (too many queries, lazy loading); locking behaviour is less visible |
| Spring JDBC (`JdbcClient`)  | Plain SQL you write: clear what happens, good for the critical reservation query                            | More code per query; manual mapping to objects                                                     |
| jOOQ                        | Type-safe SQL in Java, generated from the schema; free for PostgreSQL                                       | Code-generation step; one more library                                                             |
| MyBatis                     | SQL kept in mapper files                                                                                    | Less common in current Spring Boot projects                                                        |

A common mix: JPA for ordinary data, plain SQL for the stock and capacity reservation.

## 19. Schema migrations

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Flyway (Community) | Plain numbered SQL files; Spring Boot runs them at start-up | Undo migrations are only in the paid editions, so rollback means a new forward migration or restoring a backup |
| Liquibase | Rollback instructions included in the free version; SQL, XML or YAML | More concepts to learn (changelogs, changesets) |

With either tool, migrations must stay compatible with the previous application version while both run during a rolling or blue/green release ("expand, then contract").

## 20. Photo storage

| Option                                              | Advantages                                                                         | Disadvantages                                                       |
| --------------------------------------------------- | ---------------------------------------------------------------------------------- | ------------------------------------------------------------------- |
| S3-compatible storage container (Garage, SeaweedFS) | Standard S3 interface; scales well                                                 | One more service to run and learn                                   |
| In PostgreSQL (binary column)                       | No extra service; included in database backups; every backend copy sees the photos | The database grows; images are served through the application       |
| Shared Docker volume on disk                        | Plain files; fast                                                                  | Every backend copy must mount the same volume; needs its own backup |
| Fixed images in the repository                      | Trivial                                                                            | Managers cannot upload photos for new dishes                        |

## 21. Data persistence and recovery

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Docker named volumes + scheduled `pg_dump` backups | Simple; meets "preserve data across container replacement"; restore is one command | Backups on the same machine are lost if its disk fails, unless copied elsewhere |
| Named volumes only | No effort | No recovery from a bad migration or a deletion |
| Continuous archiving (for example pgBackRest) | Restore to any point in time | Far more than the course needs |

Whatever the choice, the restore procedure must be written down and tried at least once.
