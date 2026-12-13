# Deployment

[Back to the index](README.md). "Required by" codes are explained there.

| **#** | **Category** | **What it means for Order Up** | **Required by** | **Tool** |
| --- | --- | --- | --- | --- |
| **52** | Production host | The machine where the deployed system runs.<br>Local servers are explicitly enough. | S | Verryx_02 PC |
| **53** | Container orchestration | Starts and connects all containers, keeps data volumes, scales the backend. | S (Compose or compatible) | Docker Compose |
| **54** | Reverse proxy and load balancer | The single entry point: receives requests, spreads them across backend copies, optionally adds HTTPS. Required for scaling. | S | Caddy |
| **55** | Deployment mechanism | How a new version reaches the host automatically after a merge, with an optional manual approval. | S | Pull script on the host |
| **56** | Release strategy and rollback | How the old version is replaced, with or without downtime, and how to go back. | S, L (M2) | Blue/green |
| **57** | Performance test environment | Where load tests run, documented with its limitations. | S | CI runner + performance stack on the host |

## 52. Production host

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Your Windows PC with a static public IP** | Free; powerful; explicitly allowed ("local servers are sufficient") | Must stay on until the February interviews; exposes a home machine that also runs personal Docker services; Docker runs inside a WSL2 virtual machine; only you can maintain it |
| University server | Free; neutral; reachable by the teachers | Unknown whether one is offered; less control |
| Cloud virtual machine | Always on; Linux; every teammate can reach it | Costs money (student credits may cover it); set-up work |

**Decision: the Windows PC of a team member (Verryx_02)**, which also runs personal Docker services. Order Up runs as its own Compose project, with its own network and volumes, CPU and memory limits on every container, and only the proxy port open to the outside. See [ADR 8001](../adr/tools/8001-home-pc-docker-compose.md).

## 53. Container orchestration

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Docker Compose** | Docker's standard tool for multi-container applications; one simple file; `docker compose up --scale backend=3` covers the manual-scaling demo | No built-in rolling update or automatic rollback |
| Docker Swarm (`docker stack deploy` with the same Compose file) | Replicas, rolling updates, rollback and built-in load balancing | Few new features in years; Mirantis supports it to about 2030; extra concepts (services, stacks) |
| Kubernetes (for example k3s) | Industry standard | Not required; far too heavy for this project |

**Decision: Docker Compose.** See [ADR 8001](../adr/tools/8001-home-pc-docker-compose.md). 

## 54. Reverse proxy and load balancer

For the scaling demo the backend service must not publish a fixed host port: only the proxy is reachable from outside, and it forwards requests to the backend copies.

On a local network HTTPS is optional: the Android emulator can call plain HTTP if the app allows it in its network security configuration.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Caddy** | Follows scaled backend copies by re-resolving the service name through Docker's DNS, without the Docker socket; weighted round robin for a canary; reloads its configuration without downtime; automatic HTTPS | A new copy joins only at the next DNS refresh (one minute by default, configurable); more configuration to write than Traefik labels |
| Traefik | Finds containers by itself from Docker labels, so new backend copies join the load balancing automatically | Reads the Docker socket, which gives access to the whole host unless a socket proxy container is added; weighted routing (for a canary) needs the file provider, not labels |
| Nginx | Best known; very fast | Does not notice new copies without extra settings or a reload; HTTPS set up by hand |
| HAProxy | Excellent load balancer | More complex configuration |

**Decision: Caddy**, with dynamic upstreams that re-resolve the backend service name. See [ADR 8002](../adr/tools/8002-caddy-reverse-proxy.md). 

## 55. Deployment mechanism

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Script on the host that pulls each new release from the registry** | No port open to the internet; no host credential in GitHub; no risk from outside pull requests | The script is ours to write and maintain; delay up to the polling interval; deployments are not visible as pipeline jobs |
| Self-hosted GitHub runner on the host | No inbound ports; the deploy job runs where the containers live | Unsafe with a public repository: someone else's pull request could run code on your machine |
| GitHub-hosted runner that deploys over SSH | Standard; the host only needs SSH | SSH must be reachable from the internet; deploy key kept in secrets |
| GitHub-hosted runner that joins a private Tailscale network and deploys over SSH | No public port on the host; deployment visible in the pipeline | Tailscale account; an auth key stored in GitHub secrets; an SSH server to set up on the host |

**Decision: a script on the host pulls each new release.** It checks GitHub Container Registry at a fixed interval, pulls the images of a new version and starts the switch. See [ADR 8003](../adr/tools/8003-pull-based-deployment-blue-green.md).  
Merging the release pull request opened by release-please is the manual approval.

## 56. Release strategy and rollback

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Blue/green** | Instant switch and instant rollback through the proxy | Double resources during the switch; a script to write; the database is shared |
| Recreate ("big bang") | Trivial with Compose | Downtime at every release; rollback means redeploying the old version |
| Rolling update across backend copies | No downtime; natural once you run several copies; built into Swarm, possible with Compose through a script or plugin | Old and new versions run side by side, so database and API changes must be backward compatible |
| Canary (weighted routing in the proxy) | The new version is observed on a few users first, which fits "observed through telemetry" | Most complex; needs good metrics |

**Decision: blue/green through Caddy.** The new version starts next to the old one, Caddy moves the traffic once the health check passes, and the old version stays up for a few minutes. Rollback moves the traffic back. After each switch, error rate and latency are compared per version, and a release that makes them worse is rolled back. Database migrations stay backward compatible with the previous version. A canary can be added later through Caddy's weighted round robin. See [ADR 8003](../adr/tools/8003-pull-based-deployment-blue-green.md).

## 57. Performance test environment

Whatever the choice, the report must document the environment and its limits; for example, a load generator on the same machine competes with the application for CPU.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **A second Compose stack on the same host** | Same hardware; separate data | Shares CPU and memory with production |
| The production host, outside demo times | Most realistic | Load and test data touch the real system |
| **The CI runner** | Fully automatic in the pipeline | Small, shared machine: numbers are not representative |
| A separate machine | Does not disturb production | Different hardware from production |

**Decision: two levels.** In the pipeline, a short Gatling run against the stack started on the CI runner, with loose thresholds, catches performance regressions. The numbers for the report, and the comparison before and after scaling, come from a second Compose stack on the production host, with its own data and the same limits as production, loaded by Gatling from a separate laptop on the same home network. See [ADR 6005](../adr/tools/6005-gatling-performance-tests.md).  
The report states the limits: the home network, and the other services on the same host, which are stopped during the measurements.
