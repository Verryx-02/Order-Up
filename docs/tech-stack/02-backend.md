# Backend architecture

| **#** | **Category** | **Required by** | **Tool** |
| --- | --- | --- | --- |
| **9.a** | System architecture | S, L | Modular monolith |
| **9.b** | Code architecture | S, L | Hexagonal (all modules) |
| **10** | Backend language | S | Java |
| **11** | Backend framework | S | Spring Boot 4 |
| **12** | Build tool | L, P | Maven (backend and web app) |
| **13** | Module boundary checks | L | Spring Modulith + ArchUnit |
| **14** | API style | S | REST (JSON) |
| **15** | API documentation | P |  |
| **16** | Scheduled jobs | A | Spring `@Scheduled` sweep + PostgreSQL conditional updates |

## 9.a. System architecture

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Monolith | Simplest start; most tutorials use it | Feature boundaries erode over time; harder to defend as "clear component responsibilities and data ownership" |
| Modular monolith | One deployable; reserving ingredients and slot capacity together is a single database transaction; easy to test and deploy for a small team; lectures recommend "monolith first" | Module boundaries must be enforced by tools ([row 13](#13-module-boundary-checks)); the whole application scales as one unit |
| Microservices | Each service deploys and scales on its own | Reserving stock and capacity across services needs a distributed protocol; many containers, pipelines and network failures; the course says they are not mandatory |

**Decision: modular monolith.** See [ADR 0001](../decisions/adr/0001-modular-monolith.md). Reasons:

- **Easy to start.** One application and one deployment need far less organization than microservices, which matters on a tight schedule.
- **Clean organization and maintainability.** Each module owns its logic and data and is reached only through its public API, so the codebase stays understandable and easier to change later than a plain monolith. The boundaries are enforced by tools ([row 13](#13-module-boundary-checks)).
- **Monolith first.** As taught in the lectures (Martin Fowler's "monolith first"), microservices are hard to get right from the start. Well-drawn module boundaries are exactly where services could be cut out later. Extracting microservices is a possible future step, not a goal of this project.
- **One transaction.** Reserving ingredients and slot capacity together is a single database transaction, with no distributed protocol.

Note: modules give clean *code* boundaries, not fault isolation. The application is still one process, so a crash, a memory leak or an exhausted database connection pool in one module affects the whole application. Availability comes from running several backend copies behind the load balancer ([Deployment](08-deployment.md)).

## 9.b. Code architecture

How the code is organized *inside* each module of the modular monolith ([row 9.a](#9a-system-architecture)).

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Hexagonal (ports and adapters) | The domain (business rules) is plain Java with no Spring or JPA, so rules are unit-tested in milliseconds without a database; the domain owns the interfaces (ports) it needs, and Spring, JPA and the web layer implement them (adapters); several entry points (REST controller, scheduled job, chat agent) reuse the same use case; PIT mutation testing works well on the pure domain code | More files per feature (port, adapter, separate JPA entity, mapper); adapters need their own integration tests |
| Layered (controller → service → repository) | Fewest files; the JPA entity can be the model; familiar from most tutorials | Business rules get mixed with Spring and JPA, so testing them usually needs Spring or a database; nothing stops the layers from leaking into each other |
| Mixed (hexagonal for modules with rules, layered for plain data modules) | Saves boilerplate in modules that only store and show data | Two structures to learn and to check; "which style is this module?" debates; a layered module must be refactored once it gains rules |

**Decision: hexagonal in every module.** See [ADR 0002](../decisions/adr/0002-hexagonal-architecture.md). Reasons:

- **Almost every module has real business rules.** Ordering has order states and payment expiry; capacity has collection slots and dish limits; inventory has reserve, consume and release; availability computes the portions left when dishes share ingredients, and a dish becomes unorderable when they run out ([requirements](../requirements.md#availability-and-portions)). The menu is not plain data either: it has valid option combinations, computed prices, prices kept on submitted orders even if the menu changes, and explicit allergen data ([requirements](../requirements.md#menu-and-dishes)).
- **Consistency.** One structure for the whole codebase means one set of ArchUnit rules ([row 13](#13-module-boundary-checks)) and no debate about which style a module uses.
- **Low cost.** The extra files only feel like overhead in a small module such as identity (accounts and roles), where Spring Security does most of the work anyway.

Testing follows the same split: fast unit tests on the domain and the use cases (with fake ports), and integration tests on the adapters, for example the JPA adapter against a real PostgreSQL started with Testcontainers.

## 10. Backend language

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Java** | **Recommended by the course; every lecture tool (JUnit, ArchUnit, PIT) targets it** | **More verbose than newer languages** |
| Kotlin | Concise; same language as a native Android app | PIT (standard for Java **mutation testing**) gives poor results on Kotlin without a paid plugin; course examples are in Java |
| TypeScript (Node.js) | Same language as a React web app | Most course tools need replacements |
| Python | Strong LLM libraries | Dynamic typing for money and stock rules; course tools do not apply |

**Decision: Java.** Reasons:

- **Team experience.** Every team member has already worked with Java.
- **Course alignment.** The lecture examples and the tools shown in the course are Java-based.
- **The tools we need exist for it:** Spring Modulith for module boundaries, ArchUnit for architecture rules ([row 13](#13-module-boundary-checks)), JUnit and PIT for testing and mutation testing, and Spring AI for the menu assistant ([row 11](#11-backend-framework)).

## 11. Backend framework

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Spring Boot | Course default; An ecosystem of frameworks (Data management, AI engineering, ...) | Takes time to understand |
| Quarkus | Fast start-up, low memory | Smaller ecosystem; not covered in the course |
| Micronaut | Similar to Quarkus | Same as Quarkus |
| Jakarta EE | Official Java standard | Heavier set-up; fewer ready integrations |

**Decision: Spring Boot 4**, mainly for its ecosystem, which covers most of our needs with one consistent set of projects:

- **Spring AI** for the conversational menu assistant (LLM provider calls and the [assistant tools](04-llm-assistant.md#26-llm-actuators)). Quarkus has a comparable option (LangChain4j), but the rest of the ecosystem tips the balance.
- **Spring Modulith** to verify that the modular monolith keeps its boundaries and to generate module diagrams ([row 13](#13-module-boundary-checks)).
- **API documentation** options such as springdoc-openapi or Spring REST Docs ([row 15](#15-api-documentation)).
- **Spring Data** for data access, **Spring Security** for login and roles, **Spring Web** for the REST API, and **Micrometer** for observability ([Observation](09-observation.md)).
- It is also the course default. We use version 4 because it already brings JUnit 6, which we use for the tests ([TDR 0005](../decisions/tdr/0005-junit6-assertj.md)).

## 12. Build tool

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Maven | Course default; declarative `pom.xml`; used in lecture examples. <br><br>It's easy to use and we will use it for most of the work | Verbose XML; <br>the Android app still needs Gradle, so the repository has two build tools. |
| Gradle | One tool for backend and Android; faster | Build scripts are code, harder for beginners; course examples use Maven |

**Decision: Maven for the backend and the web app**, which are both Spring Boot applications. Reasons:

- **Flatter learning curve.** The `pom.xml` is declarative and every Maven project has the same fixed structure and lifecycle, so builds stay predictable.
- **Course alignment.** The lecture examples use Maven.
- **No tool forces Gradle.** Spring Boot, Spring Modulith, ArchUnit, PIT and openapi-generator all support Maven. Gradle's speed advantage is small at our project size.

Note on the Android client: a native Android app is built with Gradle (the Android Gradle Plugin; there is no maintained Maven alternative). This does not affect the backend: the two are separate builds, and the only link between them is the OpenAPI spec ([row 15](#15-api-documentation)). The backend's Maven build can produce the spec, and the Android project's Gradle build can generate its client code from it with openapi-generator's Gradle plugin. Gradle is the build tool of the Android app because the app is native Kotlin ([row 32](05-clients.md#32-mobile-app-technology)).

## 13. Module boundary checks

The lectures ask for at least cycle checks and some ArchUnit rules

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| ArchUnit | Any custom rule as a JUnit test | Every rule is written by you |
| Spring Modulith | Detects modules from packages; one `verify()` call fails on cycles and on access to another module's internals; also generates diagrams ([row 8](01-repository-and-process.md#8-architecture-diagrams)) | Spring only; naming conventions to learn |
| Maven or Gradle multi-module | The compiler itself blocks forbidden dependencies | More build configuration; moving code between modules is heavier |

**Decision: Spring Modulith and ArchUnit together, both from the start.** The two tools check different levels:

- **Spring Modulith** guards the boundaries *between* modules (modular monolith, [row 9.a](#9a-system-architecture)): `verify()` fails on dependency cycles and on access to another module's internals. It is part of the Spring ecosystem we use anyway, and it also generates the module diagrams.
- **ArchUnit** guards the structure *inside* the hexagonal modules ([row 9.b](#9b-code-architecture)), for example "the `domain` package must not depend on Spring or JPA". Spring Modulith is built on ArchUnit, so both run as ordinary JUnit tests.

Together they cover the lectures' requirement (cycle checks plus ArchUnit rules). The ArchUnit rules are added from day one because they are cheapest while the codebase is still empty: a framework import that slips into the domain early is painful to untangle later.

## 14. API style

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| REST with JSON | Simplest; works from the web app and Android; easy to test; best tooling for documentation | Complex screens may need several requests |
| GraphQL | The client asks for exactly the data it needs | More complex security and caching; less familiar |
| gRPC | Fast and strictly typed | Binary messages are harder to read and test by hand; too much for this project |

**Decision: REST with JSON.** See [ADR 0003](../decisions/adr/0003-rest-api.md). Reasons:

- **Both clients need the same data.** Per the requirements, the web app and the Android app show very similar screens, so GraphQL's main advantage (each client asks for exactly the fields it needs) brings little here.
- **OpenAPI tooling.** REST lets us generate the API documentation and the client code for both apps from one OpenAPI spec ([row 15](#15-api-documentation)). GraphQL has its own code generators, but they do not fit that setup.
- **No learning curve.** The team already knows REST; GraphQL adds a new query language, plus harder caching and protection against expensive queries, which the schedule does not leave time for.

Scope: this row covers only the API between our clients and our backend. Calls to the LLM provider use whatever the provider offers; Spring AI handles them, so they do not affect this choice.

## 15. API documentation

The backend is shared by two clients (web app and Android app). The candidates below therefore also produce an OpenAPI spec from which both clients' request code can be generated.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| springdoc-openapi (code first) | Generates the OpenAPI description and a Swagger UI from the controllers | Documentation is only as precise as the annotations |
| OpenAPI first + openapi-generator | Write the contract first, then generate server interfaces and the Java (web app) and Kotlin (Android) client code | The contract must be written before the code |
| Spring REST Docs | Documentation produced by passing tests, so it is always correct | More work per endpoint; no client generation |
| **Candidate:** springdoc-openapi + openapi-generator (generated clients) | The backend publishes an OpenAPI spec (a machine-readable contract: endpoints, request and response data). openapi-generator turns it into ready-made client code: data models (`Order`, `MenuItem`, `TimeSlot`) and API functions (`createOrder()`, `getMenu()`) in Java for the web app and in Kotlin for Android. Models and requests are not written twice; a renamed backend field shows up as a compile error in both clients after regenerating; client work can start as soon as the spec is agreed | One more step in the build; generated code can be clunky; the spec is only as precise as the controller annotations |
| **Candidate:** Spring REST Docs + restdocs-api-spec (OpenAPI from tests) | Same generated clients as above, but the spec comes from passing tests, so it always matches the real API | Third-party extension; more work per endpoint, since every endpoint needs a documenting test |

> **Open point: choose a candidate.** The technologies of both clients are decided: the web app is a Spring Boot application in Java ([row 30](05-clients.md#30-web-app-technology)) and the Android app is native Kotlin ([row 32](05-clients.md#32-mobile-app-technology)). openapi-generator can generate client code in both languages. We still have to decide whether it is worth the extra build step.

## 16. Scheduled jobs

Order Up needs at least one: expiring unpaid online orders after their deadline and releasing stock and capacity.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Spring `@Scheduled` alone | Built in; one annotation | With 2 or more backend copies the job runs in each copy, so expiry is processed twice |
| `@Scheduled` + ShedLock | Small library; a database lock makes only one copy run the job | One more table and lock settings to understand |
| db-scheduler | Tasks stored in PostgreSQL, safe with several copies; can schedule one-off tasks such as "expire order 42 at 12:15" | New library to learn |
| `@Scheduled` sweep + conditional updates in PostgreSQL | Built in, no new library; the database itself makes sure each order is expired exactly once, even with several backend copies | Each copy still runs the sweep (wasted but harmless work); the queries must be written carefully |
| Quartz in cluster mode | Very complete; supported by Spring Boot | Heavy configuration and many tables |

**Decision: a plain `@Scheduled` sweep, made safe by PostgreSQL itself.** Every minute or so, each backend copy runs a sweep that looks for unpaid orders whose `expiresAt` has passed. No extra library is needed, because two database techniques make sure the copies never expire the same order twice:

1. **Conditional update (needed for correctness).** The status check and the change happen in one SQL statement:
   `UPDATE orders SET status = 'EXPIRED' WHERE id = :id AND status = 'AWAITING_PAYMENT'`.
   It returns the number of changed rows. Only if it is 1 does this copy release the slot capacity and the reserved stock, in the same transaction. If it is 0, another copy already expired the order, or the customer paid in the meantime, so nothing happens. Atomic transactions alone are not enough: under PostgreSQL's default isolation, two copies can both read "order 42 is overdue" before either commits, and both would release its stock and capacity.
2. **`FOR UPDATE SKIP LOCKED` (efficiency, optional at first).** The sweep selects a batch of overdue orders with `... ORDER BY expires_at LIMIT 50 FOR UPDATE SKIP LOCKED`. Rows locked by one copy are skipped by the others, so the copies split the work instead of colliding.

Each order (or small batch) is expired in its own short transaction, not all orders in one big transaction: a big one holds locks for a long time, and a single failure would roll everything back. The rule "only an order awaiting payment can expire" also lives in the `Order` domain class ([row 9.b](#9b-code-architecture)).

The visible countdown the customer sees ([requirements](../requirements.md#payment)) is separate from the sweep: the order stores `expiresAt`, and the clients count down to it.

ShedLock and the other libraries above are not needed: they would only save the duplicated sweep work.

> **Open point: payment in progress when the deadline hits.** Example: three seconds are left, the customer presses Pay and must approve the payment on their phone; meanwhile the order expires. Proposed design:
>
> - Pressing Pay moves the order from `AWAITING_PAYMENT` to `PAYMENT_PENDING`, with the same kind of conditional update.
> - The sweep only expires `AWAITING_PAYMENT` orders, so an order in the middle of a payment is safe.
> - `PAYMENT_PENDING` has its own, longer timeout (for example 10 minutes); the payment confirmation (simulated) then marks the order paid or failed.
> - A payment that still arrives after the order expired follows the requirements: a simulated refund or a staff resolution; the order is **not** reopened automatically.
>
> This depends on the open lifecycle questions in [requirements.md](../requirements.md) (the order states while awaiting payment, and the length of the payment deadline). To confirm with the team.
