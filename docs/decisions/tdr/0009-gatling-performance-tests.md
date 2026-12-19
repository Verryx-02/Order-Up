# 0009. Run performance tests with Gatling on two levels

- Status: accepted
- Date: 2026-12-12
- Categories: [#40 Performance tests](../../tech-stack/06-testing-and-quality.md#40-performance-tests), [#57 Performance test environment](../../tech-stack/08-deployment.md#57-performance-test-environment)

## Context

The shared requirements ask for measurable performance targets and reproducible tests with representative data, ordinary workloads and peak loads.  
The report must show response-time distributions, throughput, error rates and resource use, compare results before and after scaling, and document the environment and its limits.  
Milestone 2 asks for performance tests in the pipeline.

Our situation:

- the backend is Java, built with Maven;
- the production host is a home PC that also runs personal services ([TDR 0012](0012-home-pc-docker-compose.md));
- GitHub's runners are small, shared machines.

What matters most in the choice:

- scenarios reviewed and versioned like the rest of the code;
- performance targets that fail a run when they are missed;
- numbers that represent the production host.

## Decision

We write performance scenarios with Gatling, in the backend's Maven build, and express each performance target as a Gatling assertion, so a run that misses it fails.  
Gatling scenarios are Java code, reviewed in pull requests.

The tests run on two levels:

- in the pipeline, a short run against the stack on the CI runner, with loose thresholds, catches performance regressions;
- the numbers for the report, before and after scaling, come from a second Docker Compose stack on the production host, with its own data and the same limits as production, loaded by Gatling from a separate laptop on the same home network.

## Alternatives considered

Load-testing tool:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Gatling** | **Java scenarios in the Maven build; targets become assertions that fail the build; runs from Maven with no account** | **The free edition has one load generator and a static HTML report; runs are compared by hand, since run comparison is a paid feature** |
| JMeter | Graphical editor, so test plans need no code; the most complete HTML dashboard | XML test plans are hard to review; no release since January 2024; the Maven plugin is a community project |
| k6 | Live dashboard and HTML export; experimental output to Prometheus; one lightweight binary | JavaScript or TypeScript, which the backend does not use; outside the Maven build |
| Locust | Built-in distributed mode; web interface | Python, a third language; one CPU core per process, which competes with the application on the same machine |

Where the tests run:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **The CI runner** | **Fully automatic in the pipeline** | **Small, shared machine: numbers are not representative** |
| **A second Docker Compose stack on the production host** | **Same hardware; separate data** | **Shares CPU and memory with production** |
| The production host, outside demo times | Most realistic | Load and test data touch the real system |
| A separate machine | Does not disturb production | Different hardware from production |

## Consequences

- Loose thresholds keep shared-runner noise from failing pipeline builds at random; the real targets are checked on the production host.
- The load generator runs on another laptop, so it takes no CPU from the application it measures.
- Before and after scaling, the same scenario runs twice, and the two HTML reports are compared by hand.
- Gatling measures only the client side: resource use comes from the monitoring stack.
