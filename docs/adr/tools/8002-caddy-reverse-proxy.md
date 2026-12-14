# 8002. Use Caddy as reverse proxy and load balancer

- Status: accepted
- Date: 2026-12-12
- Categories: [#54 Reverse proxy and load balancer](../../tech-stack/08-deployment.md#54-reverse-proxy-and-load-balancer)

## Context

Manual scaling needs a single entry point that spreads requests across the backend copies and notices when copies are added or removed.  
Releases without downtime ([ADR 8003](8003-pull-based-deployment-blue-green.md)) need it to switch traffic between two versions.

Our situation:

- the production host is a home PC that also holds personal data ([ADR 8001](8001-home-pc-docker-compose.md));
- Docker Compose's internal DNS resolves service names to container addresses;

What matters most in the choice:

- no component with access to the whole host;
- scaled copies join the load balancing without manual steps;
- configuration reload without downtime.

## Decision

We use Caddy, with dynamic upstreams that re-resolve the backend's service name through Docker's DNS.  
Caddy follows the scaled copies without access to the Docker socket, reloads its configuration without downtime, and can split traffic by weight.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Caddy** | **Follows scaled backend copies through Docker's DNS, without the Docker socket; reloads without downtime; automatic HTTPS** | **A new copy joins only at the next DNS refresh; more configuration to write than Traefik labels** |
| Traefik | Finds containers by itself from Docker labels, so new backend copies join the load balancing automatically | Reads the Docker socket, which gives access to the whole host unless a socket proxy container is added; |
| Nginx | Best known; very fast | Does not notice new copies without extra settings or a reload; HTTPS set up by hand |
| HAProxy | Excellent load balancer | More complex configuration |

## Consequences

- Before relying on it, we check on the host that the backend's service name resolves to every scaled copy. If it does not, this decision is revisited, with Traefik behind a socket proxy as the fallback.
- The blue/green switch is a Caddy configuration change followed by a reload.
