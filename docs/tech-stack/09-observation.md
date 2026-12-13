# Observation

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**          | **What it means for Order Up**                                                         | **Required by** | **Tool** |
| ------ | --------------------- | -------------------------------------------------------------------------------------- | --------------- | -------- |
| **58** | Application metrics   | How the backend produces numbers: requests, errors, response times, orders per minute. | S, L            |          |
| **59** | Metrics storage       | Collects the metrics and keeps them over time.                                         | S               |          |
| **60** | Dashboards and alerts | Graphs of the metrics and warnings when something goes wrong.                          | S               |          |
| **61** | Resource monitoring   | CPU and memory per container, needed in the performance reports.                       | S               |          |
| **62** | Logs                  | Where to read what happened when something fails, across all backend copies.           | P               |          |

## 58. Application metrics

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Spring Boot Actuator + Micrometer | Built into Spring; health endpoint used by the proxy and by releases; Prometheus format; custom business metrics such as orders per minute | Spring-specific |
| OpenTelemetry | Vendor-neutral; covers metrics, traces and logs | More set-up and concepts |

## 59. Metrics storage

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Prometheus | Standard; reads Actuator directly; works with Grafana | Uses noticeable memory; data kept on the host |
| VictoriaMetrics | Prometheus-compatible and lighter | Less known |
| Hosted service (for example Grafana Cloud free tier) | Nothing to run yourselves | Separate account; data leaves the machine; must reach your local host |

## 60. Dashboards and alerts

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Grafana, with Prometheus alert rules | Standard dashboards; ready-made Spring Boot dashboards to import | One more container |
| Prometheus's own web page | No set-up | No real dashboards |
| Hosted Grafana | Nothing to run | Same drawbacks as other hosted services |

## 61. Resource monitoring

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| cAdvisor | CPU and memory per container, sent to Prometheus | One more container |
| node-exporter | Metrics for the whole host | Host level only; on Windows it measures the WSL2 virtual machine, not the PC |
| `docker stats` read by hand | No set-up | Nothing recorded; manual |

## 62. Logs

Spring Boot can write structured (JSON) logs without extra libraries, which makes any of these easier to search.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| `docker compose logs` | No set-up | No search over time; lost when containers are removed; hard to follow across several copies |
| Loki + Grafana Alloy | Logs searchable in the same Grafana; light | Two more containers; use Alloy, since Promtail reached end of life in March 2026 |
| ELK stack or OpenSearch | Powerful search | Heavy on memory |
