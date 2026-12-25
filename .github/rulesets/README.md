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
| `required_status_checks` | `Backend`, `Web app` | Both jobs of [checks.yml](../workflows/checks.yml) must pass: build, tests and quality gate ([TDR 0010](../../docs/decisions/tdr/0010-static-analysis-and-quality-gate.md)) |
| `integration_id` | `15368` | Only GitHub Actions can report these checks |
| `strict_required_status_checks_policy` | `false` | A branch can be merged without the latest `main`: the checks run again on `main` after every merge |
| `do_not_enforce_on_create` | `false` | No exception when a branch is created |
| `code_scanning` | `CodeQL` | CodeQL must have analysed the pull request, and its new problems can block the merge |
| `security_alerts_threshold` | `high_or_higher` | Security problems of high or critical severity block the merge |
| `alerts_threshold` | `errors` | Among the other problems, only errors block the merge |

If you rename a job in `checks.yml`, change its name here and in the settings too. Otherwise every pull request waits for a check that never starts.
