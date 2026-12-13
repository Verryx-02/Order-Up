# 6004. Test mobile user journeys with Jetpack Compose UI tests

- Status: accepted
- Date: 2026-12-12
- Categories: [#39 Mobile end-to-end tests](../../tech-stack/06-testing-and-quality.md#39-mobile-end-to-end-tests)

## Context

The shared requirements ask us to automate the important end-to-end user journeys through both client applications, without fragile timing assumptions.

Our situation:

- this ADR assumes the Android app is written in Kotlin with Jetpack Compose;
- the app's unit tests use JUnit 4 and AssertJ;
- in CI the emulator runs on GitHub's Linux runners and each run takes several minutes.

What matters most in the choice:

- one language and one test framework for the whole app, for a team of three with little time;
- no fixed pauses in the tests.

## Decision

We test mobile user journeys with Jetpack Compose UI tests, and use Espresso for parts of the app not built with Compose.  

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Jetpack Compose UI tests, with Espresso where needed** | **Same language and framework as the unit tests; synchronized with the screen by default; the same tests run on an emulator or, much faster, on the JVM with Robolectric** | **Live inside the app project and use its code, so they are not fully black-box; the automatic wait covers only Compose screens; Android only** |
| Maestro | Open source (Apache 2.0); short, readable YAML flows; drives the app from the outside, like a user; waits automatically and tolerates delays | Another tool and format to learn; less fine-grained control; YAML selectors are not checked by the compiler, so a screen change breaks a flow only when it runs |
| Appium 4 with the UiAutomator2 driver | Uses WebDriver, like Selenium, so the tests can follow the web tests' page-object style | An Appium server and driver to install and run; slower and more prone to random failures |

## Consequences

- Emulator runs are slow, so only the main journeys get an end-to-end test. In CI they run against the backend started with Docker Compose on the same runner.
- If the mobile app technology turns out to be other than Kotlin with Jetpack Compose, this ADR is superseded.
