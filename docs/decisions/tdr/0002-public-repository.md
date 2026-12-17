# 0002. Keep the repository public

- Status: accepted
- Date: 2026-12-12
- Categories: [#2 Repository visibility](../../tech-stack/01-repository-and-process.md#2-repository-visibility)

## Context

The course asks for exactly one GitHub repository for the whole project. The shared requirements also ask us to:

- protect `main`: passing checks and one approval to merge, no direct pushes;
- run SonarQube or an equivalent in CI, with the quality gate visible in pull requests;
- automate builds, tests and deployment.

Our situation: a personal GitHub account on the Free plan owns the repository; three collaborators, no budget.

What matters most in the choice:

- every rule above can be enforced at no cost;
- enough CI minutes for builds, emulator runs and performance tests.

## Decision

We keep the repository public, because on GitHub Free only a public repository gets branch rulesets, secret scanning with push protection and unlimited Actions minutes on standard runners, and SonarQube Cloud analyses public projects without a line limit.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Public** | **Free rulesets, secret scanning with push protection, deployment approvals and unlimited Actions minutes; SonarQube Cloud without a line limit** | **Anyone can read and copy the code; self-hosted runners become dangerous** |
| Private, owner on GitHub Pro (free with the Student Developer Pack) | Code stays hidden; branch protection and environments on private repositories | No deployment "required reviewers" and no secret scanning; monthly limit on Actions minutes; SonarQube Cloud free tier limited to 50,000 lines |
| Private on GitHub Free | Code stays hidden | No branch protection at all, so "main requires checks and approval" cannot be enforced |

## Consequences

- Nothing secret or personal goes into the repository: no passwords, keys, real customer data or personal details of the production host. 
- [TDR 0001](0001-branch-protection-rulesets.md), [TDR 0010](0010-static-analysis-and-quality-gate.md) and secret scanning rely on the repository being public. If it ever becomes private, they must be reviewed.
