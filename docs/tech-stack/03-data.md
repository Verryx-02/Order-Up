# Data

| **#** | **Category** | **Required by** | **Tool** |
| --- | --- | --- | --- |
| **17** | Database | A | PostgreSQL |
| **18** | Data access | P | Spring Data JPA (Hibernate) |
| **19** | Schema migrations | S | Flyway (Community) |
| **20** | Photo storage | A | Garage (S3-compatible storage container) |
| **21** | Data persistence and recovery | S | Docker named volumes + scheduled `pg_dump` backups |

## 17. Database

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **PostgreSQL** | Reliable transactions and row locking (`SELECT … FOR UPDATE`) against overselling; free; ready Docker image for tests, most used and well supported | |
| MySQL or MariaDB | Similar, also free | Less strict SQL behaviour by default |
| H2 (embedded) | No set-up at all | Not meant for production; behaves differently from a real database server |
| MongoDB | Flexible documents | The data is relational (orders, order lines, recipes, ingredients); multi-document transactions are harder |

Why PostgreSQL:

- Two team members already know it, so set-up and onboarding are quick
- ACID transactions: the app is highly concurrent (several staff members and customers touch the same orders and stock at once), and each change must be all-or-nothing
- The data is relational, with foreign keys and constraints the database enforces
- One instance handles far more load than one restaurant generates; indexes and read replicas are the next steps if needed
- First-class support in Spring, and JSONB columns if a flexible field is ever needed

See [TDR 0019](../decisions/tdr/0019-postgresql-18-alpine.md).

## 18. Data access

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Spring Data JPA (Hibernate)** | Little code for create/read/update/delete; standard in Spring tutorials; optimistic locking with `@Version` | Generated queries can surprise (too many queries, lazy loading); locking behaviour is less visible |
| Spring JDBC (`JdbcClient`) | Plain SQL you write: clear what happens, good for the critical reservation query | More code per query; manual mapping to objects |
| jOOQ | Type-safe SQL in Java, generated from the schema; free for PostgreSQL | Code-generation step; one more library |
| MyBatis | SQL kept in mapper files | Less common in current Spring Boot projects |

A common mix: JPA for ordinary data, plain SQL for the stock and capacity reservation.

How the pieces fit: JPA is the specification (annotations such as `@Entity` and `@Version`), Hibernate is the library that implements it, and Spring Data JPA adds repository interfaces on top. One dependency, `spring-boot-starter-data-jpa`, brings in both; none of them replaces PostgreSQL.

Concurrency: ACID transactions alone do not prevent lost updates under PostgreSQL's default Read Committed level. We use optimistic locking (`@Version`) on orders, order lines and table status; database constraints everywhere; `SELECT … FOR UPDATE` for the stock and capacity reservation; and `@Transactional` on service methods. See [ADR 0004](../decisions/adr/0004-concurrency-control.md).

## 19. Schema migrations

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Flyway (Community)** | Plain SQL files, run in order of version; Spring Boot runs them at start-up | Undo migrations are only in the paid editions, so rollback means a new forward migration or restoring a backup |
| Liquibase | Rollback instructions included in the free version; SQL, XML or YAML | More concepts to learn (changelogs, changesets) |

Why Flyway:

- Simplicity: each migration is a plain SQL file named by date and time (`V2026.12.23.14.30__add_tip_to_orders.sql`, see [how to add one](../../CONTRIBUTING.md#database-migrations)), so there is no changelog format to learn
- We expect future migrations to be small (adding or dropping columns and tables), so Liquibase's extra flexibility is not needed
- Rollback is a new forward migration, or restoring a backup (see 21)

Flyway also loads the sample data, from its own folder: see [TDR 0021](../decisions/tdr/0021-sample-data-with-flyway.md).

With either tool, migrations must stay compatible with the previous application version while both run during a rolling or blue/green release ("expand, then contract").

## 20. Photo storage

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **S3-compatible storage container (Garage, SeaweedFS)** | Standard S3 interface; scales well | One more service to run and learn |
| In PostgreSQL (binary column) | No extra service; included in database backups; every backend copy sees the photos | The database grows; images are served through the application |
| Shared Docker volume on disk | Plain files; fast | Every backend copy must mount the same volume; needs its own backup |
| Fixed images in the repository | Trivial | Managers cannot upload photos for new dishes |

## 21. Data persistence and recovery

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Docker named volumes + scheduled `pg_dump` backups** | Simple; meets "preserve data across container replacement"; restore is one command | Backups on the same machine are lost if its disk fails, unless copied elsewhere |
| Named volumes only | No effort | No recovery from a bad migration or a deletion |
| Continuous archiving (for example pgBackRest) | Restore to any point in time | Far more than the course needs |

Why named volumes + `pg_dump`:

- Named volumes meet the shared requirement to preserve data across container replacement
- Scheduled `pg_dump` backups add recovery from a bad migration or a deletion, and a restore is one command
- Simple to set up and easy to copy elsewhere

Future improvement (not required for now): copy the dumps off the machine with an incremental backup tool such as restic, so a disk failure does not lose them and only changes take up space. If we do, `pg_dump` should write plain, uncompressed SQL, which restic deduplicates well.

Whatever the choice, the restore procedure must be written down and tried at least once.
