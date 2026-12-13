# 7001. Keep secrets in GitHub Actions and in Docker Compose secret files

- Status: accepted
- Date: 2026-12-12
- Categories: [#51 Secrets management](../../tech-stack/07-pipeline-and-releases.md#51-secrets-management)

## Context

Order Up needs secrets: 
- the database password, 
- the LLM API key, 
- the email (SMTP) credentials, 
- the Android signing key,
- the SonarQube Cloud token. 

Our situation:

- the repository is public ([ADR 1002](1002-public-repository.md));
- the production host pulls each release itself ([ADR 8003](8003-pull-based-deployment-blue-green.md)), so no deployment job in GitHub needs production secrets;
- the host is a home PC that also runs personal services ([ADR 8001](8001-home-pc-docker-compose.md)).

What matters most in the choice:

- security first: secrets never in Git, and never in environment variables that other processes can read;
- no external service the system depends on at run time;
- no new accounts to protect.

## Decision

We use no external secret manager, and production secrets never reach GitHub.

- On the server: Docker Compose secrets, read from files in a folder outside the repository that only the server owner's account can read. 
- In the pipeline: GitHub Actions repository secrets, only those the jobs need, such as the SonarQube Cloud token and the Android signing key.
- For local development: a committed `.env.example` with fake values; the real files are listed in `.gitignore`.

We first leaned towards an external secret manager and dropped it for two reasons: 
- the containers could not start while the service was unreachable, 
- the server would still keep a credential able to read every production secret, so the manager would not protect against the risk of a compromised server.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **GitHub Actions secrets for the pipeline + Docker Compose secrets from files on the server, never committed** | **No external service at run time; no extra accounts; secrets in two places only, both under the team's control** | **Changing a secret is manual; the files on the server are plain text while it runs; no audit log** |
| GitHub environment secrets (separate per environment) | Different secrets for test and production | Needs a deployment job in GitHub, which the pull-based deployment does not have |
| External secret manager (Infisical, Bitwarden Secrets Manager, Doppler) | One shared copy; secrets fetched at start, so none stays on disk; OpenID Connect login from GitHub Actions on some plans | Containers cannot start when the service is unreachable; the server still keeps a credential that reads every production secret; free plans lack an audit log (Infisical) or allow two users (Bitwarden Secrets Manager); new accounts to protect |
| Self-hosted secret manager (OpenBao, the open-source fork of Vault) | Audit log; short-lived database credentials | Ours to run, unseal and back up, on the same machine it protects |

## Consequences

- Outside contributors cannot read them.
- Changing a secret means updating its file on the server and, when the pipeline uses it, the GitHub secret, then restarting the affected containers.
- Only the owner's account can read the secret files, and Git never sees them.
