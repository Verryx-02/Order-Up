# 6001. Write backend tests with JUnit 6 and AssertJ

- Status: accepted
- Date: 2026-12-12
- Categories: [#34 Unit tests and assertions](../../tech-stack/06-testing-and-quality.md#34-unit-tests-and-assertions)

## Context

The shared requirements ask for unit tests of the business rules and integration tests of persistence and component interfaces.  
They treat test code as maintained software: clear intent, reusable fixtures, useful failure messages.

Our situation:

- Spring Boot 4's test starter already brings JUnit 6, AssertJ, Hamcrest and Mockito;
- JUnit 4 is on its way out: Spring Framework 7.0 deprecated `SpringRunner`, and Testcontainers 2.0 removed JUnit 4 support;
- mutation testing with PIT needs a JUnit plugin.

What matters most in the choice:

- readable assertions with detailed failure messages;
- compatibility with Spring, Testcontainers, ArchUnit and PIT;

## Decision

We write backend tests with JUnit 6 and AssertJ, because both are already in Spring Boot's test starter, AssertJ's failure messages are detailed.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **JUnit 6 + AssertJ** | **Both already in the test starter; readable assertions** | **A second, small API to learn** |
| JUnit 6 with its built-in `Assertions` only | Nothing to learn beyond JUnit | Less expressive on collections, exceptions and objects; poorer failure messages |
| JUnit 6 + Hamcrest | In the test starter | No release since August 2024; mostly the older MockMvc style |
| JUnit 4 + AssertJ | Android's default; PIT runs it without a plugin | No release since 2021; deprecated by Spring and dropped by Testcontainers 2.0; no `@ParameterizedTest`, jqwik or Jazzer |
| TestNG | Flexible grouping of tests | Not in the test starter; jqwik, Jazzer and ArchUnit's test support need JUnit |

## Consequences

- PIT's JUnit plugin is not yet confirmed with JUnit 6 ([pitest-junit5-plugin #113](https://github.com/pitest/pitest-junit5-plugin/issues/113)). We try it once the backend skeleton exists; if it fails, a new ADR revisits mutation testing.
- The Android app keeps JUnit 4, Android's default for local unit tests, with AssertJ too: two JUnit versions in the repository, one assertion style.
