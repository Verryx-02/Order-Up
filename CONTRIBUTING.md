# Contributing

How we name things and how changes reach `main`.

## Naming

| What                | Convention                                          | Examples                                                                             |
| ------------------- | --------------------------------------------------- | ------------------------------------------------------------------------------------ |
| Folders             | Lowercase kebab-case, English, no spaces or accents | `docs/tech-stack/`, `docs/decisions/`                                                      |
| Documentation files | Lowercase kebab-case, `.md`                         | `requirements.md`, `docs/decisions/adr/0001-modular-monolith.md`                               |
| Ordered files       | Zero-padded number prefix                           | `01-repository-and-process.md`; <br>ADRs and TDRs use four digits: `0001-modular-monolith.md` |
| External documents  | Keep the original name given by the course          | `docs/assignment/00_shared_requirements.pdf`                                         |

Source code follows the conventions of its language and build tool instead, for example lowercase Java packages (`com.orderup.ordering`), PascalCase Java classes and the standard Android project layout.

## Workflow

- Every piece of work starts from an issue (feature, bug or task)
- Work happens on a branch named `type/issue-number-short-description`, for example `feat/42-cancel-order`
- Changes reach `main` only through pull requests reviewed and approved by another team member; [code owners](.github/CODEOWNERS) are asked for review automatically
- Pull requests are squash-merged, so each one becomes a single commit on `main` whose message is the pull request title
- Automated tests and continuous integration run on every pull request
- Significant decisions are recorded as [decision records](docs/decisions/README.md): ADRs for the architecture, TDRs for the tools

## Commit messages and pull request titles

We write commit messages and pull request titles following [Conventional Commits](https://www.conventionalcommits.org/), a common format with a fixed structure.
### The format

```
type(scope): description
```

| Part          | What it is                                                                                   | Rules                                                                                              |
| ------------- | -------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| `type`        | The kind of change                                                                           | One of the types below, lowercase                                                                  |
| `(scope)`     | Where the change is: a module or area such as `ordering`, `kitchen`, `web`, `android`, `adr`, `tdr` | Optional, in round brackets, no space before it                                                    |
| `: `          | Separator                                                                                    | A colon followed by one space                                                                      |
| `description` | What the change does                                                                         | Lowercase, imperative ("add", not "added" or "adds"), no full stop at the end, under 72 characters |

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
