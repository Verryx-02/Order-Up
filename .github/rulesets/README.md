# Rulesets

`main.json` is the ruleset that protects `main`. GitHub imports and exports it as plain JSON, which allows no comments, so it is explained here.  
The decision behind it is [TDR 0001](../../docs/decisions/tdr/0001-branch-protection-rulesets.md).

| Field | Value | Meaning |
| --- | --- | --- |
| `name` | `main` | Name shown in Settings -> Rules -> Rulesets |
| `target` | `branch` | The ruleset applies to branches, not tags |
| `enforcement` | `active` | The rules are enforced, not only evaluated |
| `bypass_actors` | `[]` | Nobody can bypass the rules, the owner included |
| `conditions.ref_name.include` | `~DEFAULT_BRANCH` | Applies to the default branch, `main` |
| `deletion` | rule | `main` cannot be deleted |
| `non_fast_forward` | rule | No force pushes to `main` |
| `pull_request` | rule | Every change reaches `main` through a pull request |
| `required_approving_review_count` | `1` | One approval is needed |
| `dismiss_stale_reviews_on_push` | `true` | A new push cancels earlier approvals |
| `require_code_owner_review` | `false` | No CODEOWNERS approval needed |
| `require_last_push_approval` | `true` | The approval must come from someone other than the last pusher |
| `required_review_thread_resolution` | `true` | All review conversations must be resolved |
| `allowed_merge_methods` | `["squash"]` | Squash merge only: one commit per pull request on `main` |

Required status checks are not in the ruleset yet: they are added once the CI workflows exist ([TDR 0010](../../docs/decisions/tdr/0010-static-analysis-and-quality-gate.md)).

