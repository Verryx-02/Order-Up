# 0010. Analyse code with SonarQube Cloud and CodeQL, gated by "Sonar way"

- Status: accepted
- Date: 2026-12-12
- Categories: [#43 Static analysis](../../tech-stack/06-testing-and-quality.md#43-static-analysis), [#44 Quality gate](../../tech-stack/06-testing-and-quality.md#44-quality-gate)

## Context

The shared requirements ask for SonarQube or an equivalent tool in CI throughout development, with imported test coverage and a documented quality gate that reviewers can see and that must pass before merging.  
Complementary tools may cover other languages or subprojects, and exclusions must not hide project code just to pass.

Our situation:

- three components in one repository: a Java backend, a web app and a Kotlin Android app;
- the repository is public ([TDR 0002](0002-public-repository.md));
- SonarQube Cloud's free plan has no custom quality gates and analyses only pull requests that target the main branch;
- SonarQube Community Build, the self-hosted edition, does not analyse pull requests.

What matters most in the choice:

- the result appears in every pull request and blocks the merge when it fails;
- no cost and nothing to host;
- all three components analysed.

## Decision

Every pull request to `main` is analysed by SonarQube Cloud, which imports the coverage reports, and by GitHub CodeQL for security.  
Both are free for a public repository.

The quality gate is SonarQube Cloud's default.  
On new code it requires no new bugs or vulnerabilities, maintainability rating A, every new security hotspot reviewed, coverage of at least 80% and duplication of at most 3%. 

Each component (backend, web app, mobile app) is its own SonarQube Cloud project with its own coverage report.  
The required checks on `main` are the CI analysis jobs, one per component, each failing when its gate fails.

## Alternatives considered

Analysis tool:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **SonarQube Cloud + GitHub CodeQL** | **Hosted; analyses Java, Kotlin and TypeScript; analyses pull requests that target the main branch; imports coverage** | **Free plan: no custom quality gates** |
| SonarQube Community Build (self-hosted container) | Free; custom quality gates | Main branch only, so the result is not visible in pull requests as required |
| Checkstyle + PMD + SpotBugs (Maven plugins) | Free; run in the build and can fail it | No single dashboard; Java only |
| Android Lint or detekt (Kotlin), ESLint (TypeScript) | Tailored to each language | One tool per subproject |

Quality gate:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **SonarQube Cloud default gate, documented** | **No set-up** | **Cannot be changed on the free plan** |
| Custom gate on a paid SonarQube Cloud plan | Exactly the conditions we would choose | Costs money |
| Own gate in the pipeline: minimum coverage, mutation score and zero PMD/SpotBugs violations | Free; defined and documented in the repository | We choose and maintain the thresholds; no single dashboard |
| Default Sonar gate + own pipeline thresholds | Covers both views | Two places to look |

## Consequences

- The 80% coverage on new code cannot be lowered, so tests are written with the code, not afterwards.
- Code is excluded from analysis only with a written justification.
