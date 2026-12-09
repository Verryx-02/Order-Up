# Testing and quality

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**               | **What it means for Order Up**                                                                                                     | **Required by** | **Tool**                        |
| ------ | -------------------------- | ---------------------------------------------------------------------------------------------------------------------------------- | --------------- | ------------------------------- |
| **34** | Unit tests and assertions  | Framework to write and run small, fast tests of business rules, with readable checks.                                              | S, L            | JUnit                           |
| **35** | Test doubles (mocking)     | Stand-ins for the database, LLM, email or payment inside unit tests.                                                               | L               | Mockito                         |
| **36** | Integration tests          | Tests that run the code with a real database and real component interfaces.                                                        | S               | Testcontainers                  |
| **37** | Acceptance criteria format | How each feature's acceptance criteria are written so that a test can check them and link back to the issue.                       | S               | Plain JUnit                     |
| **38** | Web end-to-end tests       | A robot that uses the web app like a person, running complete workflows.                                                           | S, L            | Selenium WebDriver              |
| **39** | Mobile end-to-end tests    | The same for the Android app.                                                                                                      | S               |                                 |
| **40** | Performance tests          | Simulated ordinary and peak load (the lunch rush): response-time distributions, throughput, error rates, before and after scaling. | S, L            | JMeter                          |
| **41** | Code coverage              | Measures which lines the tests execute; results imported into the analysis tool.                                                   | S               | JaCoCo                          |
| **42** | Mutation testing           | Injects small bugs to check whether the tests catch them; a stronger measure than coverage.                                        | L               | PIT                             |
| **43** | Static analysis            | Reads code without running it and flags bugs, duplication and complexity, for every subproject.                                    | S               | SonarQube Cloud + GitHub CodeQL |
| **44** | Quality gate               | The pass/fail rule on analysis results: documented, visible in pull requests, required before merging.                             | S               | SonarQube Cloud default gate    |

## 34. Unit tests and assertions

| Option                                                       | Advantages                                                                           | Disadvantages                                                                              |
| ------------------------------------------------------------ | ------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------ |
| JUnit (Jupiter 6, the version Spring Boot 4 ships) + AssertJ | Course default; already included in Spring Boot's test starter; also used on Android | Some plugins built for JUnit 5 (jqwik, PIT's JUnit plugin) must be checked against JUnit 6 |
| TestNG                                                       | Flexible grouping of tests                                                           | Not used in the course; weaker Spring integration                                          |

## 35. Test doubles (mocking)

| Option                                                  | Advantages                                                | Disadvantages                                                                |
| ------------------------------------------------------- | --------------------------------------------------------- | ---------------------------------------------------------------------------- |
| Mockito                                                 | Standard; included in Spring Boot's test starter          | Overuse ties tests to implementation details, which the course warns against |
| Hand-written fakes (for example a fake payment gateway) | Clear and reusable; fit the "ports" of a hexagonal design | More code to write                                                           |
| MockK                                                   | Made for Kotlin (Android app)                             | Kotlin only                                                                  |

Most projects combine fakes for external services with Mockito for the rest.

## 36. Integration tests

| Option                   | Advantages                                                                                  | Disadvantages                                                                         |
| ------------------------ | ------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------- |
| Testcontainers           | Starts a real PostgreSQL (and Mailpit) in Docker for the tests; same database as production | Needs Docker on the machine (available on GitHub's Linux runners); slower start       |
| In-memory database (H2)  | Fast; no Docker                                                                             | Behaves differently from PostgreSQL, especially locking, which gives false confidence |
| One shared test database | Simple                                                                                      | Tests interfere with each other and depend on leftover data                           |

## 37. Acceptance criteria format

| Option                                                                                                                 | Advantages                                                                   | Disadvantages                                   |
| ---------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------- | ----------------------------------------------- |
| Plain JUnit tests named after the criterion and issue (for example `ORD12_customerCannotCancelAfterPreparationStarts`) | No new tool                                                                  | Criteria are readable only in code              |
| Cucumber ("Given / When / Then" scenarios in plain English)                                                            | Criteria are readable by anyone, executable, and taggable with issue numbers | An extra layer (step definitions) to maintain   |
| Given/When/Then in the issue template + JUnit tests that cite the issue                                                | Criteria live in the issue, next to the discussion                           | The link between issue and test is kept by hand |

## 38. Web end-to-end tests

| Option                               | Advantages                                                                      | Disadvantages                                                    |
| ------------------------------------ | ------------------------------------------------------------------------------- | ---------------------------------------------------------------- |
| Selenium WebDriver                   | Course tool; widely known                                                       | Waiting for the page is your job, so tests get flaky more easily |
| Playwright for Java                  | Waits automatically (less flaky); records traces and videos for debugging; fast | Not the course tool                                              |
| REST Assured (API level, no browser) | Tests whole business workflows quickly                                          | Does not test the screens; a complement, not a replacement       |

## 39. Mobile end-to-end tests

| Option                      | Advantages                                                             | Disadvantages                             |
| --------------------------- | ---------------------------------------------------------------------- | ----------------------------------------- |
| Espresso / Compose UI tests | Official, fast, written in Kotlin                                      | Live inside the app project; Android only |
| Maestro                     | Simple YAML test flows; tests the app from the outside; quick to start | Separate tool; less fine-grained control  |
| Appium                      | Same WebDriver idea as Selenium; works with any app technology         | Heavy set-up; slower and flakier          |

The Android emulator runs on GitHub's Linux runners with hardware acceleration, but each run takes minutes.

## 40. Performance tests

The report must show response-time distributions, throughput, error rates and resource use, before and after scaling.

| Option  | Advantages                                                                                             | Disadvantages                     |
| ------- | ------------------------------------------------------------------------------------------------------ | --------------------------------- |
| JMeter  | Course tool; graphical editor; HTML report with percentiles                                            | XML test plans are hard to review |
| Gatling | Tests written as Java code, reviewable in pull requests; clear reports with percentiles and throughput | Not the course tool               |
| k6      | Short JavaScript scripts; integrates with Grafana                                                      | Another language                  |
| Locust  | Python scripts                                                                                         | Another language                  |

## 41. Code coverage

| Option | Advantages                                           | Disadvantages       |
| ------ | ---------------------------------------------------- | ------------------- |
| JaCoCo | Standard for Java and Android; imported by SonarQube | Nothing significant |
| Kover  | Designed for Kotlin                                  | Kotlin only         |

## 42. Mutation testing

| Option                     | Advantages                                                               | Disadvantages                                                           |
| -------------------------- | ------------------------------------------------------------------------ | ----------------------------------------------------------------------- |
| PIT                        | The Java standard, shown in the lectures; Maven plugin; incremental mode | Slow on large code; its JUnit plugin must be verified with JUnit 6      |
| PIT + Arcmutate extensions | Better Kotlin support; faster                                            | Commercial                                                              |

## 43. Static analysis

The course asks for SonarQube "or an equivalent", plus complementary tools where a subproject needs them.

| Option                                               | Advantages                                                                                                         | Disadvantages                                                                                                       |
| ---------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------- |
| SonarQube Cloud + GitHub CodeQL                      | Hosted; analyses Java, Kotlin and TypeScript; analyses pull requests that target the main branch; imports coverage | Free plan: no custom quality gates; private code limited to 50,000 lines and 5 members                              |
| SonarQube Community Build (self-hosted container)    | Free; custom quality gates                                                                                         | Main branch only: no pull request analysis or decoration, so the result is not visible in pull requests as required |
| Checkstyle + PMD + SpotBugs (Maven plugins)          | Free; run in the build and can fail it                                                                             | No single dashboard; Java only                                                                                      |
| Android Lint or detekt (Kotlin), ESLint (TypeScript) | Tailored to each language                                                                                          | One tool per subproject                                                                                             |

## 44. Quality gate

| Option                                                                                                                         | Advantages                                            | Disadvantages                                  |
| ------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------- | ---------------------------------------------- |
| SonarQube Cloud default gate ("Sonar way"), documented                                                                         | No set-up                                             | Cannot be changed on the free plan             |
| Custom gate on a paid SonarQube Cloud plan                                                                                     | Exactly what the requirement describes                | Costs money                                    |
| Own gate in the pipeline: minimum coverage (JaCoCo), mutation score (PIT) and zero PMD/SpotBugs violations as a required check | Free; defined and documented by you in the repository | You choose the thresholds; no single dashboard |
| Default Sonar gate + own pipeline thresholds                                                                                   | Covers both views                                     | Two places to look                             |
