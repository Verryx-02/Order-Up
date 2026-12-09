# Deployment

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**                    | **What it means for Order Up**                                                                                              | **Required by**           | **Tool**       |
| ------ | ------------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ------------------------- | -------------- |
| **52** | Production host                 | The machine where the deployed system runs.<br>Local servers are explicitly enough.                                         | S                         | Verryx_02 PC   |
| **53** | Container orchestration         | Starts and connects all containers, keeps data volumes, scales the backend.                                                 | S (Compose or compatible) | Docker compose |
| **54** | Reverse proxy and load balancer | The single entry point: receives requests, spreads them across backend copies, optionally adds HTTPS. Required for scaling. | S                         | Traefik        |
| **55** | Deployment mechanism            | How a new version reaches the host automatically after a merge, with an optional manual approval.                           | S                         |                |
| **56** | Release strategy and rollback   | How the old version is replaced, with or without downtime, and how to go back.                                              | S, L (M2)                 |                |
| **57** | Performance test environment    | Where load tests run, documented with its limitations.                                                                      | S                         |                |

## 52. Production host

| Option                                  | Advantages                                                          | Disadvantages                                                                                                                           |
| --------------------------------------- | ------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| Your Windows PC with a static public IP | Free; powerful; explicitly allowed ("local servers are sufficient") | Must stay on until the February interviews; exposes a home machine; Docker runs inside a WSL2 virtual machine; only you can maintain it |
| University server                       | Free; neutral; reachable by the teachers                            | Unknown whether one is offered; less control                                                                                            |
| Cloud virtual machine                   | Always on; Linux; every teammate can reach it                       | Costs money (student credits may cover it); set-up work                                                                                 |

## 53. Container orchestration

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Docker Compose | Named by the course; one simple file; `docker compose up --scale backend=3` covers the manual-scaling demo | No built-in rolling update or automatic rollback |
| Docker Swarm (`docker stack deploy` with the same Compose file) | Replicas, rolling updates, rollback and built-in load balancing | Few new features in years; Mirantis supports it to about 2030; extra concepts (services, stacks) |
| Kubernetes (for example k3s) | Industry standard | Not required; far too heavy for this project |

## 54. Reverse proxy and load balancer

For the scaling demo the backend service must not publish a fixed host port: only the proxy is reachable from outside, and it forwards requests to the backend copies.

On a local network HTTPS is optional: the Android emulator can call plain HTTP if the app allows it in its network security configuration.

| Option  | Advantages                                                                                                                          | Disadvantages                                                                       |
| ------- | ----------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------- |
| Traefik | Finds containers by itself from Docker labels, so new backend copies join the load balancing automatically; automatic configuration | Label-based configuration takes getting used to                                     |
| Caddy   | Very short configuration; automatic HTTPS                                                                                           | Needs dynamic upstream settings to follow scaled copies                             |
| Nginx   | Best known; very fast                                                                                                               | Does not notice new copies without extra settings or a reload; HTTPS set up by hand |
| HAProxy | Excellent load balancer                                                                                                             | More complex configuration                                                          |

## 55. Deployment mechanism

The course accepts a manual release approval. A "Run workflow" button (`workflow_dispatch`) works on every plan; environment "required reviewers" work only on public repositories (or GitHub Enterprise).

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Self-hosted GitHub runner on the host | No inbound ports; the deploy job runs where the containers live | Unsafe with a public repository: someone else's pull request could run code on your machine |
| GitHub-hosted runner that deploys over SSH | Standard; the host only needs SSH | SSH must be reachable from the internet; deploy key kept in secrets |
| Agent on the host that pulls new images from the registry | No production credentials in the pipeline | Watchtower, the best-known agent, was archived in December 2025; deployments are less visible in the pipeline |

## 56. Release strategy and rollback

Milestone 2 asks for a release strategy observed through telemetry, and the shared requirements ask for documented rollback.

| Option                                 | Advantages                                                                                                           | Disadvantages                                                                                  |
| -------------------------------------- | -------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| Blue/green                             | Instant switch and instant rollback through the proxy                                                                | Double resources during the switch; a script to write; the database is shared                  |
| Recreate ("big bang")                  | Trivial with Compose                                                                                                 | Downtime at every release; rollback means redeploying the old version                          |
| Rolling update across backend copies   | No downtime; natural once you run several copies; built into Swarm, possible with Compose through a script or plugin | Old and new versions run side by side, so database and API changes must be backward compatible |
| Canary (weighted routing in the proxy) | The new version is observed on a few users first, which fits "observed through telemetry"                            | Most complex; needs good metrics                                                               |

## 57. Performance test environment

Whatever the choice, the report must document the environment and its limits; for example, a load generator on the same machine competes with the application for CPU.

| Option                                  | Advantages                      | Disadvantages                                         |
| --------------------------------------- | ------------------------------- | ----------------------------------------------------- |
| The production host, outside demo times | Most realistic                  | Load and test data touch the real system              |
| A second Compose stack on the same host | Same hardware; separate data    | Shares CPU and memory with production                 |
| The CI runner                           | Fully automatic in the pipeline | Small, shared machine: numbers are not representative |
| A separate machine                      | Does not disturb production     | Different hardware from production                    |
