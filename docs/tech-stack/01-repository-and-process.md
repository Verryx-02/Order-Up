# Repository and process

[Back to the index](README.md). "Required by" codes are explained there.

| **#** | **Category**                  | **What it means for Order Up**                                                                                                                                                    | **Required by** | **Tool**         |
| ----- | ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------- | ---------------- |
| **1** | Repository hosting            | The online home of all code, issues and pull requests. The course requires exactly one repository holding backend, web app, mobile app, tests, deployment and docs in subfolders. | S <br>Fixed     | GitHub           |
| **2** | Repository visibility         | Whether anyone can read the repository. <br>It decides which GitHub and SonarQube features are free, and whether other teams can see your code.                                   | P (affects S)   | Public           |
| **3** | Branch protection             | Rules that stop direct pushes to `main`: every change needs passing checks and one teammate's approval.                                                                           | S               | Github (Classic) |
| **4** | Project board                 | Shared board with the prioritized backlog, owners, status, milestones and dependencies. Its history counts as evidence.                                                           | S               | Github project   |
| **5** | Requirements traceability     | A way to follow each feature from its issue and acceptance criteria to the pull requests, the acceptance tests and the release.                                                   | S               | Github           |
| **6** | Code review                   | How teammates review pull requests: correctness, design, readability, tests. AI review may only add to a human one.                                                               | S, L, Fixed     | GitHub reviews   |
| **7** | Architecture decision records | One short document per important decision: what was decided, the alternatives, why.                                                                                               | S, L            |                  |
| **8** | Architecture diagrams         | Pictures of the components and their dependencies, kept consistent with the code.                                                                                                 | S               |                  |

## 1. Repository hosting

Fixed by the course: one GitHub repository. The only decision left is the folder layout, which the root README must explain.

## 2. Repository visibility

| Option                                                              | Advantages                                                                                                                                                                 | Disadvantages                                                                                                                                             |
| ------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Public**                                                          | Free branch protection, secret scanning with push protection, deployment approvals and unlimited Actions minutes on standard runners; SonarQube Cloud without a line limit | Anyone can read and copy the code; self-hosted runners become dangerous                                                                                   |
| Private, owner on GitHub Pro (free with the Student Developer Pack) | Code stays hidden; Pro unlocks branch protection and environments on private repositories                                                                                  | Deployment "required reviewers" and secret scanning stay unavailable; monthly limit on Actions minutes; SonarQube Cloud free tier limited to 50,000 lines |
| Private on GitHub Free                                              | Code stays hidden                                                                                                                                                          | No branch protection at all, so the rule "main requires checks and approval" cannot be enforced                                                           |

## 3. Branch protection

Both options are GitHub features; availability follows [row 2](#2-repository-visibility).

| Option                          | Advantages                                                              | Disadvantages                               |
| ------------------------------- | ----------------------------------------------------------------------- | ------------------------------------------- |
| **Classic branch protection rules** | **Simple, widely documented**                                               | **Older mechanism, being replaced by rulesets** |
| Rulesets                        | Newer; several rules in one place; visible to everyone with read access | More settings to understand                 |

## 4. Project board

| Option          | Advantages                                                                                         | Disadvantages                                                     |
| --------------- | -------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- |
| **GitHub Projects** | **Inside GitHub: issues, pull requests, milestones and links in one place; free; named by the course** | **Fewer reports than Jira**                                           |
| Jira            | Strong sprint planning, reports and dependencies                                                   | Separate tool; linking to GitHub needs an integration; more setup |
| Trello          | Very simple                                                                                        | Weak on dependencies, milestones and links to pull requests       |

## 5. Requirements traceability

| Option                                                                                                                        | Advantages                                                                        | Disadvantages                                                                                                                  |
| ----------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| **GitHub links only: issue numbers in pull requests ("Closes #12"), issue IDs in test names, issues listed in release notes** | **No extra tool**                                                                 | **Relies on discipline but we can handle it through a todolist to read before any merge or a template to fill during the PRs** |
| Cucumber tags such as `@issue-12` on acceptance scenarios                                                                     | Acceptance tests carry the issue link and the criterion text                      | Adds one more tool                                                                                                             |
| Allure Report                                                                                                                 | Test report that links each test to its issue and shows which features have tests | One more tool to configure and publish                                                                                         |

## 6. Code review

Fixed by the course: GitHub pull request reviews with at least one approval. 
An AI reviewer is an optional addition: it catches small issues early, but cannot replace a teammate's review and its use must be disclosed under the course's AI rules.

## 7. Architecture decision records

| Option                                                                           | Advantages                                                                            | Disadvantages                          |
| -------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------- | -------------------------------------- |
| Markdown files in `docs/adr/`, Nygard template (Context, Decision, Consequences) | Shortest format, as seen in lectures                                                  | Little room for comparing alternatives |
| Markdown files, MADR template                                                    | Explicit "considered options" with pros and cons, matching "decisions and trade-offs" | Slightly longer to write               |
| Log4brains on top of either                                                      | Turns the ADR files into a browsable website                                          | Extra Node.js tool; optional           |

## 8. Architecture diagrams

| Option                                 | Advantages                                                                                               | Disadvantages                                      |
| -------------------------------------- | -------------------------------------------------------------------------------------------------------- | -------------------------------------------------- |
| Mermaid inside Markdown                | GitHub renders it directly; plain text, reviewable in pull requests                                      | Limited control over layout                        |
| PlantUML or Structurizr DSL (C4 model) | Standard views: context, containers, components                                                          | Needs a renderer; another syntax to learn          |
| Spring Modulith Documenter             | Generates component diagrams from the actual code, so documentation cannot drift from the implementation | Only with Spring Modulith; covers the backend only |
