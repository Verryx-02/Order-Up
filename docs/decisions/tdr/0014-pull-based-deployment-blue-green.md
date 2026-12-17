# 0014. Deploy by pulling releases on the host, with blue/green switching

- Status: accepted
- Date: 2026-12-12
- Categories: [#55 Deployment mechanism](../../tech-stack/08-deployment.md#55-deployment-mechanism), [#56 Release strategy and rollback](../../tech-stack/08-deployment.md#56-release-strategy-and-rollback)

## Context

The shared requirements ask us to automate the deployment of the backend and the web app, and to document configuration, database migrations and rollback; a manual release approval is acceptable.  
Milestone 2 asks for automatic deployment after a merge and a release strategy observed through telemetry.

Our situation:

- the repository is public ([TDR 0002](0002-public-repository.md)), and GitHub recommends self-hosted runners only for private repositories, because a pull request from a fork could run code on the runner's machine;
- the host is a home PC that also runs personal services ([TDR 0012](0012-home-pc-docker-compose.md));
- images are published to GitHub Container Registry, and release-please opens a release pull request with the next version;
- the backend copies share one PostgreSQL database.

What matters most in the choice:

- no port open to the internet and no host credential stored in GitHub;
- no downtime at release, and a fast way back.

## Decision

A script on the host checks GitHub Container Registry at a fixed interval and, when a new version appears, pulls its images and switches to it. Merging the release pull request opened by release-please is the manual approval.

The switch is blue/green through Caddy ([TDR 0013](0013-caddy-reverse-proxy.md)):

1. the new version starts next to the old one;
2. Caddy moves the traffic once the new version's health check passes;
3. the old version stays up for a few minutes, then stops.

Rollback moves the traffic back to the old version.  
After each switch, error rate and latency are compared per version, and a release that makes them worse is rolled back.

## Alternatives considered

Deployment mechanism:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Script on the host that pulls each new release from the registry** | **No port open to the internet; no host credential in GitHub; no risk from outside pull requests** | **The script is ours to write and maintain; a release reaches production up to one polling interval after its images are published; deployments are not visible as pipeline jobs** |
| Self-hosted GitHub runner on the host | No inbound ports; the deploy job runs where the containers live | Unsafe with a public repository: someone else's pull request could run code on the host |
| GitHub-hosted runner that deploys over SSH | Standard; the host only needs SSH | SSH must be reachable from the internet; deploy key kept in secrets |
| GitHub-hosted runner that joins a private Tailscale network and deploys over SSH | No public port on the host; deployment visible in the pipeline | A Tailscale account; an auth key in GitHub secrets; an SSH server to set up on the host |

Release strategy:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Blue/green** | **Instant switch and instant rollback through the proxy** | **Double resources during the switch; a script to write; the database is shared** |
| Recreate ("big bang") | Trivial with Docker Compose | Downtime at every release; rollback means redeploying the old version |
| Rolling update across backend copies | No downtime; natural with several copies | Not built into Docker Compose; old and new versions run side by side |
| Canary (weighted routing in the proxy) | The new version is observed on a few users first | Most complex; needs good metrics |

## Consequences

- We write the script ourselves.
- Deployments do not appear as pipeline jobs, so the script logs every switch and rollback, and the telemetry shows the running version.
- Database migrations stay backward compatible with the previous version, because both versions use the same database during a switch and after a rollback.
- During a switch the host runs two backend versions