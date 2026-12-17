# 0012. Deploy on a team member's home PC with Docker Compose

- Status: accepted
- Date: 2026-12-12
- Categories: [#52 Production host](../../tech-stack/08-deployment.md#52-production-host), [#53 Container orchestration](../../tech-stack/08-deployment.md#53-container-orchestration)

## Context

The shared requirements ask us to run the backend, the web app and the supporting services in Docker containers, defined with Docker Compose or a compatible tool, to keep data across container replacement, and to demonstrate deployment and manual scaling.  
Local servers are enough; cloud and Kubernetes are not required.

Our situation:

- a team member offers a Windows PC, where Docker runs inside WSL2;
- the PC is used every day and already runs personal Docker services;
- the system must stay reachable until the interviews in February 2027;
- no budget.

What matters most in the choice:

- no cost;
- Order Up cannot harm, or be harmed by, the other services on the same machine;
- the simplest setup that covers deployment and manual scaling.

## Decision

We deploy on that PC with Docker Compose. Order Up runs as its own Docker Compose project, with its own network and volumes, CPU and memory limits on every container, and only the reverse proxy's port open to the outside.  
Manual scaling uses `docker compose up --scale backend=N`.

The PC is free, powerful and allowed by the course.  
Releases without downtime are the deployment script's job ([TDR 0014](0014-pull-based-deployment-blue-green.md)).

## Alternatives considered

Production host:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Team member's Windows PC with a static public IP** | **Free; powerful; explicitly allowed ("local servers are sufficient")** | **Must stay on until the February interviews; exposes a home machine that also runs personal services; Docker runs inside a WSL2 virtual machine; only its owner can maintain it** |
| University server | Free; neutral; reachable by the teachers | Unknown whether one is offered |
| Cloud virtual machine | Always on; Linux; every teammate can reach it | Costs money; set-up work |

Container orchestration:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Docker Compose** | **Docker's standard tool; one simple file; `--scale` covers the manual-scaling demo** | **No built-in rolling update or automatic rollback** |
| Docker Swarm (`docker stack deploy` with the same Compose file) | Replicas, rolling updates, rollback and built-in load balancing | Switches the host's Docker engine, shared with personal services, into Swarm mode; few new features in years; extra concepts (services, stacks) |


## Consequences

- The system is available only while the PC is on. 
- Application data lives in named Docker volumes, so it survives container replacement.
- The backend and the web app publish no host port: the reverse proxy ([TDR 0013](0013-caddy-reverse-proxy.md)) is the single entry point.