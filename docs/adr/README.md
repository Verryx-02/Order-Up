# Architecture Decision Records

This folder holds the Architecture Decision Records (ADRs) of Order Up.

An ADR is a short, versioned document that records one significant decision: 
- the situation that required it, 
- what we decided, 
- which alternatives we considered,
- what follows from the choice.  
It answers the question "why is it like this?", which is the first thing lost when a project grows.

## When to write one

Write an ADR for decisions that shape the architecture or are expensive to change, such as the architectural style, authentication, live updates, deployment or the client technologies.  
Small tool choices stay in the [technical stack](../tech-stack/README.md) table.

An accepted ADR is never rewritten. If a decision changes, add a new ADR and mark the old one as superseded.

## Naming

One file per decision, numbered in order: `NNNN-short-title.md`,  
for example `0001-modular-monolith.md`.

## Template

```markdown
# NNNN. Title

- Status: proposed | accepted | superseded by NNNN
- Date: YYYY-MM-DD

## Context
The problem and the forces that matter (requirements, constraints).

## Decision
What we decided, in one or two sentences.

## Alternatives considered
Each option with its main advantages and disadvantages.

## Consequences
What becomes easier, what becomes harder, and what we must do next.
```

## Index

| ADR | Title | Status |
| --- | ----- | ------ |
|     |       |        |
