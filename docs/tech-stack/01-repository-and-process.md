# Repository and process

[Back to the index](README.md). "Required by" codes are explained there.

| **#** | **Category** | **What it means for Order Up** | **Required by** | **Tool** |
| --- | --- | --- | --- | --- |
| **1** | Repository hosting | The online home of all code, issues and pull requests. | S <br>Fixed | GitHub |
| **2** | Repository visibility | Whether anyone can read the repository. | P (affects S) | Public |
| **3** | Branch protection | Rules that stop direct pushes to `main`: every change needs passing checks and one teammate's approval. | S | GitHub rulesets |
| **4** | Project board | Shared board with the prioritized backlog, owners, status, milestones and dependencies. | S | GitHub Projects |
| **5** | Requirements traceability | A way to follow each feature from its issue and acceptance criteria to the pull requests, the acceptance tests and the release. | S | GitHub links |
| **6** | Code review | How teammates review pull requests. | S, L, Fixed | GitHub reviews |
| **7** | Architecture decision records | One short document per important decision. | S, L | MADR (Markdown) |
| **8** | Architecture diagrams | Pictures of the components and their dependencies, kept consistent with the code. | S | Mermaid + Spring Modulith Documenter |

## 1. Repository hosting

Fixed by the course: one GitHub repository. The only decision left is the folder layout, which the root README must explain.

## 2. Repository visibility

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Public** | Free branch protection, secret scanning with push protection, deployment approvals and unlimited Actions minutes on standard runners; SonarQube Cloud without a line limit | Anyone can read and copy the code; self-hosted runners become dangerous |
| Private, owner on GitHub Pro (free with the Student Developer Pack) | Code stays hidden; Pro unlocks branch protection and environments on private repositories | Deployment "required reviewers" and secret scanning stay unavailable; monthly limit on Actions minutes; SonarQube Cloud free tier limited to 50,000 lines |
| Private on GitHub Free | Code stays hidden | No branch protection at all, so the rule "main requires checks and approval" cannot be enforced |

**Decision: public.** See [ADR 1002](../adr/tools/1002-public-repository.md).

## 3. Branch protection

Both options are GitHub features; availability depends on the repository visibility.
They can protect the same branch together, in which case the most restrictive rule applies.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Classic branch protection rules | Simple, widely documented; "Do not allow bypassing" binds the owner too | Settings visible only to admins; the configuration exists only in the repository settings |
| **Rulesets** | **Visible to everyone with read access, teachers included; exportable as JSON and versioned in the repository; status checks can be named before CI exists** | **More settings to understand; owner bypass on a personal repository is not documented, so it is checked after set-up** |

**Decision: a ruleset on `main`**, replacing the classic rule. See [ADR 1001](../adr/tools/1001-branch-protection-rulesets.md).

## 4. Project board

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **GitHub Projects** | **Inside GitHub: issues, pull requests, milestones and links in one place; free.** | **Fewer reports than Jira** |
| Jira | Strong sprint planning, reports and dependencies | Separate tool; linking to GitHub needs an integration; more setup. |
| Trello | Very simple | Weak on dependencies, milestones and links to pull requests |

**Decision: GitHub Projects**, on the [Order Up board](https://github.com/users/Verryx-02/projects/6). How we use it:

- Status: Todo, In progress, In review, Done. Whoever starts an issue moves it to In progress by hand; closing the issue or merging its pull request moves it to Done automatically.
- Every issue has a milestone and at least one assignee. Issues the whole team owns, such as milestone goals and course submissions, are assigned to all three of us.
- Large pieces of work are split into sub-issues, so the parent issue shows the progress.
- Priorities are agreed verbally and are not tracked on the board.
- The history of each issue (status changes, assignments, links) is the evidence of planning that the course asks for.

## 5. Requirements traceability

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **GitHub links only: issue numbers in pull requests ("Closes #12"), issue IDs in test names, issues listed in release notes** | **No extra tool** | **Relies on discipline but we can handle it through a todolist to read before any merge or a template to fill during the PRs** |
| Cucumber tags such as `@issue-12` on acceptance scenarios | Acceptance tests carry the issue link and the criterion text | Adds one more tool |
| Allure Report | Test report that links each test to its issue and shows which features have tests | One more tool to configure and publish |

**Decision: GitHub links only**, with no extra tool. Each link of the chain:

- Issue -> acceptance criteria: a task list in the issue. A criterion is ticked only when its acceptance test exists, with the test's name written next to it, so the issue list shows incomplete coverage ("2 of 5").
- Issue -> pull requests: "Closes #N" in the pull request. The search `is:open -linked:pr` lists the issues that no pull request implements yet.
- Criterion -> acceptance test: the test identifier carries the issue number, in the format that `CONTRIBUTING.md` defines together with the first acceptance test.
- Pull request -> release: the release notes list the merged pull requests, each linked to its issue, with the tool chosen for versioning and release notes.

## 6. Code review

Fixed by the course: GitHub pull request reviews with at least one approval. 
An AI reviewer is an optional addition: it catches small issues early, but cannot replace a teammate's review.

## 7. Architecture decision records

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Markdown files in `docs/adr/`, Nygard template (Context, Decision, Consequences) | Shortest format | Little room for comparing alternatives |
| **Markdown files, MADR template** | **Explicit "considered options" with pros and cons, matching "decisions and trade-offs"** | **Slightly longer to write** |
| Log4brains on top of either | Turns the ADR files into a browsable website | Extra Node.js tool; optional |

**Decision: Markdown files with our reduced MADR template** ([template](../adr/template.md)).

## 8. Architecture diagrams

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Mermaid inside Markdown** | **GitHub renders it directly; plain text, reviewable in pull requests** | **Limited control over layout** |
| PlantUML or Structurizr DSL (C4 model) | Standard views: context, containers, components | Needs a renderer; another syntax to learn |
| **Spring Modulith Documenter** | **Generates component diagrams from the actual code, so documentation cannot drift from the implementation** | **Only with Spring Modulith; covers the backend only** |

**Decision: Mermaid for the diagrams we draw, and Spring Modulith Documenter for the backend module diagram.**
Mermaid lives inside the Markdown files, so GitHub shows it and reviewers see diagram changes in pull requests.
The module diagram is generated from the code, so it cannot drift from the implementation.
