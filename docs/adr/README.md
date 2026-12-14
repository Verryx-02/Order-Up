# Architecture Decision Records

This folder holds the Architecture Decision Records (ADRs) of Order Up.

An ADR is a short, versioned document that records one significant decision:
- the situation that required it,
- what we decided,
- which alternatives we considered,
- what follows from the choice.

It answers the question "why is it like this?"

## Folders

| Folder | What goes there |
| --- | --- |
| [architecture/](architecture/) | How the system is built: architectural style, modules, communication, data |
| [tools/](tools/) | Which tools we use |

Both folders use the same [template](template.md), with four-digit numbers:

- a decision made for the [technical stack](../tech-stack/README.md): the first digit is the number of the stack file the decision comes from, followed by a three-digit sequence within that file. Each file has one sequence, shared by both folders. For example, the first ADR from `06-testing-and-quality.md` is `6001`, the second `6002`. An ADR that covers categories from two files takes the number of the file with its main category;
- any later decision: the next free number from `0001`, in one sequence shared by both folders. Choose it when you open the pull request, after checking `main` and the other open pull requests.

## When to write one

Write an ADR for a decision that is expensive to change or that someone could reasonably question.
One ADR records one decision: categories that are decided together share an ADR.
Choices fixed by the course, or with no real alternative, only need their row in the technical stack table.

An accepted ADR is never rewritten. If a decision changes, add a new ADR and mark the old one as superseded.

## How to add one

Copy the [template](template.md) into the right folder and name it `NNNN-short-title.md` in kebab-case, numbered as described above,
for example `architecture/2001-modular-monolith.md` or `tools/6001-junit6-assertj.md`.
