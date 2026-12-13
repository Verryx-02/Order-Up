# Backend architecture

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**           | **What it means for Order Up**                                                                                                                               | **Required by**            | **Tool**         |
| ------ | ---------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------- | ---------------- |
| **9**  | Architectural style    | One program split into modules, or several programs talking over the network. Must be justified.                                                             | S, L                       | Modular monolith |
| **10** | Backend language       | The language of the business rules: stock, reservations, orders, payments.                                                                                   | S (Java recommended)       | Java             |
| **11** | Backend framework      | Ready-made structure for web requests, security, database access and configuration. Simplified frameworks such as Streamlit are excluded.                    | S                          |                  |
| **12** | Build tool             | Downloads libraries, compiles, runs tests and produces the runnable application, identically on every laptop and in CI.                                      | L, P                       |                  |
| **13** | Module boundary checks | Automated tests that fail the build when a module reaches into another's internals or modules depend on each other in a circle.                              | L (cycle checks, ArchUnit) |                  |
| **14** | API style              | The "language" the web app and the Android app use to talk to the shared backend.                                                                            | S                          | REST             |
| **15** | API documentation      | A machine-readable list of every request the backend accepts, so both clients and the tests use it correctly.                                                | P                          |                  |
| **16** | Scheduled jobs         | Work that runs on a timer, such as expiring unpaid online orders and releasing their stock. With several backend copies it must run once, not once per copy. | A, S                       |                  |

## 9. Architectural style

| Option                                             | Advantages                                                                                                                                                                       | Disadvantages                                                                                                                                                      |
| -------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Modular monolith                                   | One deployable; reserving ingredients and slot capacity together is a single database transaction; easy to test and deploy for a small team; lectures recommend "monolith first" | Module boundaries must be enforced by tools ([row 13](#13-module-boundary-checks)); the whole application scales as one unit                                                                     |
| Layered monolith (controller, service, repository) | Simplest start; most tutorials use it                                                                                                                                            | Feature boundaries erode over time; harder to defend as "clear component responsibilities and data ownership"                                                      |
| Microservices                                      | Each service deploys and scales on its own                                                                                                                                       | Reserving stock and capacity across services needs a distributed protocol; many containers, pipelines and network failures; the course says they are not mandatory |

## 10. Backend language

| Option               | Advantages                                                                      | Disadvantages                                                                                                                |
| -------------------- | ------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------- |
| **Java**                 | **Recommended by the course; every lecture tool (JUnit, ArchUnit, PIT) targets it** | **More verbose than newer languages**                                                                                            |
| Kotlin               | Concise; same language as a native Android app                                  | PIT (standard for Java **mutation testing**) gives poor results on Kotlin without a paid plugin; course examples are in Java |
| TypeScript (Node.js) | Same language as a React web app                                                | Most course tools need replacements                                                                                          |
| Python               | Strong LLM libraries                                                            | Dynamic typing for money and stock rules; course tools do not apply                                                          |

## 11. Backend framework

| Option      | Advantages                                                                                                           | Disadvantages                                |
| ----------- | -------------------------------------------------------------------------------------------------------------------- | -------------------------------------------- |
| Spring Boot | Course default; ready integrations for security, data, LLM (Spring AI) and metrics (Actuator); largest documentation | Takes time to understand                     |
| Quarkus     | Fast start-up, low memory                                                                                            | Smaller ecosystem; not covered in the course |
| Micronaut   | Similar to Quarkus                                                                                                   | Same as Quarkus                              |
| Jakarta EE  | Official Java standard                                                                                               | Heavier set-up; fewer ready integrations     |

## 12. Build tool

| Option | Advantages                                                                                                                        | Disadvantages                                                                               |
| ------ | --------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| Maven  | Course default; declarative `pom.xml`; used in lecture examples. <br><br>It's easy to use and we will use it for most of the work | Verbose XML; <br>the Android app still needs Gradle, so the repository has two build tools. |
| Gradle | One tool for backend and Android; faster                                                                                          | Build scripts are code, harder for beginners; course examples use Maven                     |

## 13. Module boundary checks

The lectures ask for at least cycle checks and some ArchUnit rules

| Option                       | Advantages                                                                                                                                      | Disadvantages                                                    |
| ---------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------- |
| ArchUnit                     | Any custom rule as a JUnit test                                                                                                                 | Every rule is written by you                                     |
| Spring Modulith              | Detects modules from packages; one `verify()` call fails on cycles and on access to another module's internals; also generates diagrams ([row 8](01-repository-and-process.md#8-architecture-diagrams)) | Spring only; naming conventions to learn                         |
| Maven or Gradle multi-module | The compiler itself blocks forbidden dependencies                                                                                               | More build configuration; moving code between modules is heavier |

## 14. API style

| Option         | Advantages                                                                             | Disadvantages                                               |
| -------------- | -------------------------------------------------------------------------------------- | ----------------------------------------------------------- |
| REST with JSON | Simplest; works from browser and Android; easy to test; best tooling for documentation | Complex screens may need several requests                   |
| GraphQL        | The client asks for exactly the data it needs                                          | More complex security and caching; less familiar            |
| gRPC           | Fast and strictly typed                                                                | Browsers cannot call it directly; too much for this project |

## 15. API documentation

| Option                            | Advantages                                                                                          | Disadvantages                                       |
| --------------------------------- | --------------------------------------------------------------------------------------------------- | --------------------------------------------------- |
| springdoc-openapi (code first)    | Generates the OpenAPI description and a Swagger UI from the controllers                             | Documentation is only as precise as the annotations |
| OpenAPI first + openapi-generator | Write the contract first, then generate server interfaces and the Android or TypeScript client code | The contract must be written before the code        |
| Spring REST Docs                  | Documentation produced by passing tests, so it is always correct                                    | More work per endpoint; no client generation        |

## 16. Scheduled jobs

Order Up needs at least one: expiring unpaid online orders after their deadline and releasing stock and capacity.

| Option                    | Advantages                                                                                                          | Disadvantages                                                                         |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------- |
| Spring `@Scheduled` alone | Built in; one annotation                                                                                            | With 2 or more backend copies the job runs in each copy, so expiry is processed twice |
| `@Scheduled` + ShedLock   | Small library; a database lock makes only one copy run the job                                                      | One more table and lock settings to understand                                        |
| db-scheduler              | Tasks stored in PostgreSQL, safe with several copies; can schedule one-off tasks such as "expire order 42 at 12:15" | New library to learn                                                                  |
| Quartz in cluster mode    | Very complete; supported by Spring Boot                                                                             | Heavy configuration and many tables                                                   |
