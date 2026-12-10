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
| ------ | --------------- |
| [architecture/](architecture/) | How the system is built: architectural style, modules, communication, data |
| [tools/](tools/) | Which tools we use, for the [technical stack](../tech-stack/README.md) categories |

Each folder has its own numbering. Both use the same [template](template.md).

## When to write one

Write an ADR for a decision that is expensive to change or that someone could reasonably question.
One ADR records one decision: categories that are decided together share an ADR.
Choices fixed by the course, or with no real alternative, only need their row in the technical stack table.

An accepted ADR is never rewritten. If a decision changes, add a new ADR and mark the old one as superseded.

## How to add one

Copy the [template](template.md) into the right folder and name it `NNNN-short-title.md` in kebab-case, with the next free number in that folder,
for example `architecture/0001-modular-monolith-hexagonal.md`.
