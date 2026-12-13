# Testing and quality

[Back to the index](README.md). "Required by" codes are explained there.

| **#** | **Category** | **What it means for Order Up** | **Required by** | **Tool** |
| --- | --- | --- | --- | --- |
| **34** | Unit tests and assertions | Framework to write and run small, fast tests of business rules, with readable checks. | S, L | JUnit 6 + AssertJ |
| **35** | Test doubles (mocking) | Stand-ins for the database, LLM, email or payment inside unit tests. | L | Hand-written fakes + Mockito |
| **36** | Integration tests | Tests that run the code with a real database and real component interfaces. | S | Testcontainers |
| **38** | Web end-to-end tests | A bot that uses the web app like a person, running complete workflows. | S, L | Selenium WebDriver |
| **39** | Mobile end-to-end tests | The same for the Android app. | S | Compose UI tests + Espresso |
| **40** | Performance tests | Simulated ordinary and peak load (the lunch rush): response-time distributions, throughput, error rates, before and after scaling. | S, L | Gatling |
| **41** | Code coverage | Measures which lines the tests execute; results imported into the analysis tool. | S | JaCoCo |
| **42** | Mutation testing | Injects small bugs to check whether the tests catch them; a stronger measure than coverage. | L | PIT |
| **43** | Static analysis | Reads code without running it and flags bugs, duplication and complexity, for every subproject. | S | SonarQube Cloud + GitHub CodeQL |
| **44** | Quality gate | The pass/fail rule on analysis results: documented, visible in pull requests, required before merging. | S | SonarQube Cloud default gate |

## 34. Unit tests and assertions

Spring Boot 4 ships JUnit 6, and Spring Framework 7 deprecates its JUnit 4 support, so the real choice is the assertion library.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **JUnit 6 + AssertJ** | **Both already in Spring Boot's test starter; Spring's `MockMvcTester` for REST tests is built on AssertJ; readable assertions with detailed failure messages** | **A second, small API to learn** |
| JUnit 6 with its built-in `Assertions` only | Nothing to learn beyond JUnit | Less expressive on collections, exceptions and objects; poorer failure messages |
| JUnit 6 + Hamcrest | In Spring Boot's test starter | No release since August 2024; mostly the older MockMvc style |
| JUnit 4 + AssertJ | Android's default; PIT runs it without a plugin | No release since 2021; Spring deprecates `SpringRunner` and Testcontainers 2.0 dropped JUnit 4; no `@ParameterizedTest`, jqwik or Jazzer |
| TestNG | Flexible grouping of tests | Not in Spring Boot's test starter; jqwik, Jazzer and ArchUnit's test support run on JUnit only |

**Decision: JUnit 6 + AssertJ for the backend.** See [ADR 6001](../adr/tools/6001-junit6-assertj.md).

- PIT's JUnit plugin is not yet confirmed with JUnit 6 

## 35. Test doubles (mocking)

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Mockito** | **Standard; included in Spring Boot's test starter** | **Overuse ties tests to implementation details, so they break when the code is refactored** |
| **Hand-written fakes (for example a fake payment gateway)** | **Clear and reusable; fit the "ports" of a hexagonal design** | **More code to write** |
| MockK | Made for Kotlin (Android app) | Kotlin only |

**Decision: hand-written fakes for the domain's ports to external services (payment, LLM, email, clock), Mockito for the rest.** 

## 36. Integration tests

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Testcontainers** | **Starts a real PostgreSQL (and Mailpit) in Docker for the tests; same database as production** | **Needs Docker on the machine (available on GitHub's Linux runners); slower start** |
| In-memory database (H2) | Fast; no Docker | Behaves differently from PostgreSQL, especially locking, which gives false confidence |
| One shared test database | Simple | Tests interfere with each other and depend on leftover data |

**Decision: Testcontainers** (version managed by Spring Boot), with a real PostgreSQL (module `testcontainers-postgresql`) and Mailpit for the account-recovery emails. See [ADR 6002](../adr/tools/6002-testcontainers.md).  
Concurrent stock reservations must be tested against PostgreSQL's own locking.

## 38. Web end-to-end tests

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Selenium WebDriver** | **Drives the real installed browsers; largest community and documentation; Selenium Grid runs tests in parallel** | **Waiting for the page is your job, so tests get flaky more easily** |
| Playwright for Java | Waits automatically (less flaky); records traces and videos for debugging; fast | Ships a Node.js driver inside the Java library and downloads its own browsers, which CI must install or cache; smaller Java community than Selenium |
| REST Assured (API level, no browser) | Tests whole business workflows quickly | Does not test the screens; a complement, not a replacement |

**Decision: Selenium WebDriver**, with the Page Object pattern. Page objects wait with explicit conditions (`WebDriverWait`), never with fixed pauses, so the tests do not depend on timing. See [ADR 6003](../adr/tools/6003-selenium-web-e2e.md).

## 39. Mobile end-to-end tests

A mobile end-to-end test starts the app on an Android emulator, goes through a whole user journey (for example, placing an order) and checks what the screen shows, while the app talks to a real backend. These tests are slow, so only the main journeys get one; faster tests cover the rest.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Compose UI tests, with Espresso where needed** | Written in Kotlin with JUnit 4 and AssertJ, like the app's unit tests; synchronized with the screen by default: each check waits until the Compose screen is idle, so tests need no fixed pauses; the same tests run on an emulator or, much faster, on the JVM | Live inside the app project and use its code, so they are not fully black-box; Android only |
| Maestro | Open source (Apache 2.0); short, readable YAML flows; drives the app from the outside, like a user; waits automatically and tolerates delays | A separate tool and format to learn; less fine-grained control; selectors in YAML are not checked by the compiler, so a change to the screens breaks a flow only when it runs |
| Appium 4 with the UiAutomator2 driver | Uses WebDriver, the protocol behind Selenium, so the tests can follow the same page-object style as the web tests | An Appium server and driver to install and run; slower and more prone to random failures |

**Decision: Compose UI tests, with Espresso where needed.** See [ADR 6004](../adr/tools/6004-jetpack-compose-ui-tests.md).

## 40. Performance tests

The report must show response-time distributions, throughput, error rates and resource use, before and after scaling.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Gatling** | **Scenarios are Java code in the Maven build, reviewed in pull requests and reusing test data; performance targets become assertions that fail the build; runs from Maven with no account** | **The free edition uses one load generator and a static HTML report; comparing two runs (before and after scaling) is done by hand, since run comparison is a paid feature** |
| JMeter | Graphical editor, so test plans are built without code; the most complete HTML dashboard (percentiles over time, response-time distribution, throughput, error table) | XML test plans are hard to review in pull requests; no release since January 2024; the Maven plugin is a community project |
| k6 | Live dashboard and HTML export; can send its metrics to Prometheus, next to the resource metrics; one lightweight binary | JavaScript or TypeScript, a language the backend does not use; not part of the Maven build; the Prometheus output is still experimental |
| Locust | Distributed mode built in; web interface | Python, a third language; one CPU core per process, which competes with the application when both run on the same machine |

**Decision: Gatling**, with scenarios in the backend's Maven build. Each performance target is written as a Gatling assertion, so a run that misses it fails. See [ADR 6005](../adr/tools/6005-gatling-performance-tests.md).  
Results before and after scaling are compared from the two HTML reports.

## 41. Code coverage

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **JaCoCo** | **Standard for Java and Android; imported by SonarQube** | **Nothing significant** |
| Kover | Designed for Kotlin | Kotlin only |

**Decision: JaCoCo**
## 42. Mutation testing

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **PIT** | **Most widely used mutation tool for Java; Maven plugin; incremental mode; HTML report per class** | **Slow on large code; its JUnit plugin must be verified with JUnit 6** |
| PIT + Arcmutate extensions | Better Kotlin support; faster | Commercial |

**Decision: PIT**, run on the domain code. Its JUnit plugin is not yet confirmed with JUnit 6 ([pitest-junit5-plugin #113](https://github.com/pitest/pitest-junit5-plugin/issues/113)): it is tried as soon as the backend skeleton exists, and the decision is revisited if it fails.

## 43. Static analysis

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **SonarQube Cloud + GitHub CodeQL** | **Hosted; analyses Java, Kotlin and TypeScript; analyses pull requests that target the main branch; imports coverage** | **Free plan: no custom quality gates** |
| SonarQube Community Build (self-hosted container) | Free; custom quality gates | Main branch only: no pull request analysis or decoration, so the result is not visible in pull requests as required |
| Checkstyle + PMD + SpotBugs (Maven plugins) | Free; run in the build and can fail it | No single dashboard; Java only |
| Android Lint or detekt (Kotlin), ESLint (TypeScript) | Tailored to each language | One tool per subproject |

**Decision: SonarQube Cloud + GitHub CodeQL.** SonarQube Cloud analyses every pull request to `main` and imports the JaCoCo coverage; CodeQL adds security analysis. Both are free for a public repository. See [ADR 6006](../adr/tools/6006-static-analysis-and-quality-gate.md). 

## 44. Quality gate

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **SonarQube Cloud default gate ("Sonar way"), documented** | No set-up | Cannot be changed on the free plan |
| Custom gate on a paid SonarQube Cloud plan | Exactly what the requirement describes | Costs money |
| Own gate in the pipeline: minimum coverage (JaCoCo), mutation score (PIT) and zero PMD/SpotBugs violations as a required check | Free; defined and documented by you in the repository | You choose the thresholds; no single dashboard |
| Default Sonar gate + own pipeline thresholds | Covers both views | Two places to look |

**Decision: the SonarQube Cloud default gate ("Sonar way")**, documented with its conditions on new code: no new bugs, no new vulnerabilities, maintainability rating A, every new security hotspot reviewed, coverage of at least 80% and duplication of at most 3%. Coverage and duplication are not checked when fewer than 20 lines are new. See [ADR 6006](../adr/tools/6006-static-analysis-and-quality-gate.md).

- One SonarQube Cloud project per component (backend, web app, mobile app), each importing its own coverage report, because new code without a coverage report is expected to count as 0% and fail the gate.
- The required checks on `main` are the CI jobs that run the analyses, one per component, each failing when its gate fails (`sonar.qualitygate.wait`, to be verified when the workflows are written). Separate job names avoid three checks sharing the name "SonarCloud Code Analysis".
- Code is excluded from analysis only with a written justification.
