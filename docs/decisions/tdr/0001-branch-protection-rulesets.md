# 0001. Protect main with a GitHub ruleset

- Status: accepted
- Date: 2026-12-12
- Categories: [#3 Branch protection](../../tech-stack/01-repository-and-process.md#3-branch-protection)

## Context

The shared requirements ask that merging into `main` needs passing checks and the approval of at least one other group member, with no direct pushes to bypass it.

Our situation:

- the repository is public, owned by a personal GitHub account on the Free plan, with three collaborators;
- pull requests are squash-merged;

What matters most in the choice:

- the rule binds everyone;
- teammates and teachers can see the rule that is actually applied;
- the configuration is versioned and reviewed like the rest of the repository.

## Decision

We protect `main` with a repository ruleset, versioned in [`.github/rulesets/main.json`](../../../.github/rulesets/main.json). 
The ruleset targets the default branch and requires:

- a pull request before merging, 
- one approval from someone other than the last pusher, 
- approvals dismissed by new commits, 
- all review conversations resolved, 
- squash as the only merge method;
- no force pushes and no deletion of `main`.

We choose a ruleset because anyone with read access can see it, and because it is exported and imported as JSON, so its history lives in the repository.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Ruleset, classic rule removed** | **Visible to anyone with read access; exported and imported as JSON, so it is versioned** | **More settings to understand** |
| Classic branch protection rule, completed with the missing settings | Already configured; "Do not allow bypassing" is documented to bind the owner; widely documented | Visible only to admins; the configuration lives only in the repository settings, with no reviewable history |
| Ruleset and classic rule together | Both mechanisms active | No extra protection, since the most restrictive rule applies anyway; two places to keep consistent |

## Consequences

- A new push dismisses earlier approvals and the last pusher cannot approve, so every fix after a review needs a fresh approval from someone else. This stays workable with three people, and it is what makes reviewers check the revised code.
