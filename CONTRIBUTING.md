# Contributing

How we name things and how changes reach `main`.

## Naming

| What | Convention | Examples |
| --- | --- | --- |
| Folders | Lowercase kebab-case, English, no spaces or accents | `docs/tech-stack/`, `docs/decisions/` |
| Documentation files | Lowercase kebab-case, `.md` | `requirements.md`, `docs/decisions/adr/0001-modular-monolith.md` |
| Ordered files | Zero-padded number prefix | `01-repository-and-process.md`; <br>ADRs and TDRs use four digits: `0001-modular-monolith.md` |
| External documents | Keep the original name given by the course | `docs/assignment/00_shared_requirements.pdf` |

Source code follows the conventions of its language and build tool instead, for example lowercase Java packages (`com.orderup.ordering`), PascalCase Java classes and the standard Android project layout.

## Workflow

- Every piece of work starts from an issue (feature, bug or task)
- Work happens on a branch named `type/issue-number-short-description`, for example `feat/42-cancel-order`
- Changes reach `main` only through pull requests reviewed and approved by another team member; [code owners](.github/CODEOWNERS) are asked for review automatically
- Pull requests are squash-merged, so each one becomes a single commit on `main` whose message is the pull request title
- Automated tests and continuous integration run on every pull request
- Significant decisions are recorded as [decision records](docs/decisions/README.md): ADRs for the architecture, TDRs for the tools

## Database migrations

The database tables are created and changed only by migrations: SQL files that [Flyway](docs/tech-stack/03-data.md#19-schema-migrations) runs once each, in order, when the backend starts.

To change the database, add a file to `backend/src/main/resources/db/migration`, named after the date and time when you create it:

```
V<year>.<month>.<day>.<hour>.<minute>__<what_it_does>.sql
```

For example, `V2026.12.23.14.30__create_dishes.sql`. With date and time, two branches do not use the same version by accident.

- Month, day, hour and minute always have two digits.
- Two underscores separate the date from the description.
- The description is in English, lowercase, with single underscores between the words.

A wrong name makes the build fail: `MigrationNamesTest` checks them all.

Three rules to follow:

- **A migration on `main` never changes.** Flyway notices the change and the backend does not start. To correct it, add a new migration.
- **Wait for what you need.** Branches are merged in any order. If your migration uses a table that is not on `main` yet, merge the other branch first.
- **Run `./mvnw clean` after you rename or delete a migration, or change branch.** Otherwise the old file stays in `target/`, and Flyway still runs it.
  If the backend then stops with `Detected applied migration not resolved locally`, your local database has a table from the other branch: start again from an empty database.

### Sample data

The sample menu and the other sample data are migrations too, but they go in `backend/src/main/resources/db/sample`, so that the tests do not load them ([TDR 0021](docs/decisions/tdr/0021-sample-data-with-flyway.md)).

- Names and rules are the same as above.
- Find the other rows by name, not by ID: `WHERE name = 'Margherita pizza'`.
- To correct a mistake, add a new file that changes the row only if it still has the old value, so that the changes of the manager stay:

  ```sql
  UPDATE dishes SET price = 8.80 WHERE name = 'Margherita pizza' AND price = 8.50;
  ```

## Definition of Done

A piece of work is done when every point below holds.
Only then is its issue closed, which moves it to Done on the [project board](https://github.com/users/Verryx-02/projects/6).
Points marked *(code)* apply only to changes to code: documentation-only work skips them.

1. **Acceptance criteria met.** Every acceptance criterion in the issue is satisfied. *(code)* Each criterion of a feature is checked by an acceptance test, which names its issue in a tag, for example `@Tag("issue-41")`.
2. **Tests and quality checks pass.** *(code)* New or changed behavior is covered by unit tests, and by integration tests where it touches the database or another component. All tests and the quality gate pass.
3. **Review findings resolved.** Another team member has approved the pull request after the last change.
4. **Documentation updated.** The README, docs, ADRs, TDRs and diagrams affected by the change are updated in the same pull request.
5. **Integrated and deployable.** The pull request is merged into `main`. *(code)* What we deploy builds from `main`.

## Commit messages and pull request titles

We write commit messages and pull request titles following [Conventional Commits](https://www.conventionalcommits.org/), a common format with a fixed structure.

### The format

```
type(scope): description
```

| Part | What it is | Rules |
| --- | --- | --- |
| `type` | The kind of change | One of the types below, lowercase |
| `(scope)` | Where the change is: a module or area such as `ordering`, `kitchen`, `web`, `android`, `adr`, `tdr` | Optional, in round brackets, no space before it |
| `: ` | Separator | A colon followed by one space |
| `description` | What the change does | Lowercase, imperative ("add", not "added" or "adds"), no full stop at the end, under 72 characters |

Tip for the description: it should complete the sentence *"If applied, this commit will …"*, for example "… **add a cancel button to the order page**".

### Choosing the type

| Type | Use it when | Example |
| --- | --- | --- |
| `feat` | Users get something new | `feat(ordering): add a cancel button to the order page` |
| `fix` | Something that was broken now works | `fix(kitchen): keep the board order after a refresh` |
| `docs` | Only documentation changes | `docs(adr): record the modular monolith decision` |
| `test` | Only tests are added or changed | `test(payment): cover duplicate payment confirmations` |
| `refactor` | The code is restructured, but its behavior does not change | `refactor(menu): extract the price calculation` |
| `ci` | The pipeline changes (GitHub Actions) | `ci: run backend tests on pull requests` |
| `build` | The build or its dependencies change (Maven, Gradle, Docker) | `build: add the PostgreSQL driver` |
| `chore` | Anything else that users and the code do not notice | `chore: ignore IDE settings in .gitignore` |

### Longer messages

The first line is often enough. When the reason for a change is not obvious, add a body after a blank line, and reference the issue at the end:

```
fix(payment): ignore repeated payment confirmations

The payment simulator can send the same confirmation twice.
The second one is now recognized by its id and ignored.

Refs #42
```

### Breaking changes

If a change breaks something that other parts rely on, such as renaming an API endpoint the apps call, add `!` after the type or scope: `feat(api)!: rename the order endpoints`.

### Branch commits and the pull request title

Pull requests are squash-merged: all the commits of a branch become **one** commit on `main`, and its message is the **pull request title**.
So the title is the message that really counts, and the reviewer checks it before approving.

## Pull request descriptin

The description explains the change, so that the reviewer understands the logic before reading the code.
The [template](.github/pull_request_template.md) says what to write in each section.
