# 6003. Test web user journeys with Selenium WebDriver

- Status: accepted
- Date: 2026-12-12
- Categories: [#38 Web end-to-end tests](../../tech-stack/06-testing-and-quality.md#38-web-end-to-end-tests)

## Context

The shared requirements ask us to automate the important end-to-end user journeys through both client applications and to make acceptance testing a substantial part of the test strategy.  
Tests must check observable behaviour, without fragile timing assumptions.

Our situation:

- the backend and its tests are in Java, built with Maven, and the tests also run in CI;

What matters most in the choice:

- tests that stay reliable as the screens change;
- a tool the team can learn quickly, with plenty of documentation;
- the same language as the backend tests.

## Decision

We test web user journeys with Selenium WebDriver and the Page Object pattern.  
Selenium drives the real installed browsers and has the largest community and documentation for Java.  
Waiting for the page is our job.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Selenium WebDriver** | **Drives the real installed browsers; largest community and documentation; Selenium Grid runs tests in parallel** | **Waiting for the page is our job, so tests get flaky more easily** |
| Playwright for Java | Waits automatically, so tests are less flaky; records traces and videos for debugging; fast | Ships a Node.js driver inside the Java library and downloads its own browsers, which CI must install or cache; smaller Java community |
| REST Assured (API level, no browser) | Tests whole business workflows quickly | Does not test the screens; a complement, not a replacement |

## Consequences

- Every wait lives in a page object and uses an explicit condition. 

