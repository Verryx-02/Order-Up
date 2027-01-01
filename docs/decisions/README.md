# Decision records

This folder holds the decisions of Order Up that are expensive to change or that someone could reasonably question.

A decision record is a short document about one significant decision:
- the situation that required it,
- what we decided,
- which alternatives we considered,
- what follows from the choice.

It answers the question "why is it like this?"

## ADR or TDR?

| Record | What goes there | Folder |
| --- | --- | --- |
| Architecture Decision Record (ADR) | How the system is structured: architectural style, modules, communication, data | [adr/](adr/) |
| Tool Decision Record (TDR) | Which tools we use, and how we build, test and release with them | [tdr/](tdr/) |

An ADR describes the structure: the parts of the system and how they communicate.
Every other choice, about tools, hosting or the way we build, test and release, is a TDR.
For example, "deliver live updates by polling" is an ADR, "use Caddy as reverse proxy" is a TDR.

The overview of all the tools is in the [technical stack](../tech-stack/README.md).

## When to write one

One record holds one decision: categories that are decided together share a record.
Choices fixed by the course, or with no real alternative, only need their row in the technical stack table.

## Records do not change

Once a record is on `main`, its content is never changed.
If the decision changes, add a new record and change the status of the old one from `accepted`:

- to `replaced by ADR NNNN`, if the old decision is no longer valid.
- to `accepted, updated by ADR NNNN`, if the new record changes only a part of it and the rest is still valid.

In both cases, link to the new record. It can also be a TDR.

The only other edits allowed are typos and links to files that moved, because they do not touch the decision.

These rules apply from the merge of [pull request 26](https://github.com/Verryx-02/Order-Up/pull/26), which renamed all the records and changed some of them as a one-time cleanup.

## How to add one

1. Copy the [template](#template) into a new file in `adr/` or `tdr/`, named `NNNN-short-title.md` in kebab-case.
2. Take the next free number of that folder on `main`. Each folder has its own sequence, from `0001`.
3. If another pull request with the same number is merged first, take the next number before merging yours.

## How to keep references working

- After the merge, the number and the file name never change. A replaced record stays in its folder.
- Always cite a record with its prefix and a link, for example `[ADR 0001](adr/0001-modular-monolith.md)`.
- If you rename or move any other file, update the links to it in the same pull request.

## Template

```markdown
# NNNN. Title

- Status: accepted | accepted, updated by ADR NNNN or TDR NNNN | replaced by ADR NNNN or TDR NNNN
- Date: YYYY-MM-DD
- Categories: [#NN Category](../../tech-stack/0X-section.md#nn-category)

## Context

Describe the problem:

- What must we solve? Which requirements does it come from (assignment, shared requirements, lectures)?
- What matters most in the choice, for example simplicity, reliability, cost, team skills?
- What limits our options, for example our stack, deadlines, course rules?

## Decision

We use / We build ... because ...

## Alternatives considered

Include the chosen option too.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
|  |  |  |

## Consequences

What this choice forces us to do or to watch out for in Order Up.
```
