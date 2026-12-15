# Observation

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**          | **What it means for Order Up**                                                         | **Required by** | **Tool** |
| ------ | --------------------- | -------------------------------------------------------------------------------------- | --------------- | -------- |
| **58** | Application metrics   | How the backend produces numbers: requests, errors, response times, orders per minute. | S, L            | Spring Boot Actuator + Micrometer |
| **59** | Metrics storage       | Collects the metrics and keeps them over time.                                         | S               | Prometheus |
| **60** | Dashboards and alerts | Graphs of the metrics and warnings when something goes wrong.                          | S               | Grafana |
| **61** | Resource monitoring   | CPU and memory per container, needed in the performance reports.                       | S               | cAdvisor |
| **62** | Logs                  | Where to read what happened when something fails, across all backend copies.           | P               | Loki + Grafana Alloy |

## 58. Application metrics

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Spring Boot Actuator + Micrometer** | **Built into Spring Boot, which configures Micrometer automatically. With the registry available, one line of code increments the order counter.** | **Works only with Spring Boot. The Prometheus endpoint must be enabled and exposed internally.** |
| OpenTelemetry | Vendor-neutral. Covers metrics, traces and logs across services in several languages. | More setup and concepts. Spring Boot's own OTLP metrics export still uses Micrometer. We have little need for tracing across services in a single Java monolith. |

**Decision: Spring Boot Actuator + Micrometer.** See [ADR 9001](../adr/tools/9001-prometheus-grafana-loki-observation.md).

## 59. Metrics storage

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Prometheus** | **Built-in data source in Grafana. We choose how long data is kept.** | **Data only on our one machine, with no replication if its disk fails. Not exact enough for billing, so order and payment records stay in the database.** |
| VictoriaMetrics | Prometheus-compatible. Uses less RAM according to its makers' benchmarks. | Calculated rates can differ from Prometheus, so we must check orders per minute. We expect resource savings to matter mainly at larger scale. |
| Grafana Cloud (free tier) | No storage or dashboards to run ourselves. A local agent pushes the data out, so no inbound ports are needed. | 14-day retention on the free tier is too short for the February interviews. Separate account. Data leaves the machine. |
| SigNoz or OpenObserve | Metrics, logs and traces in one product, with dashboards and alerts in one interface. | SigNoz needs ClickHouse and at least 4 GB allocated to Docker. Its Windows guide specifies native Docker Engine in WSL2. For OpenObserve logs in Grafana, we would install an extra plugin. |

**Decision: Prometheus.** See [ADR 9001](../adr/tools/9001-prometheus-grafana-loki-observation.md).

## 60. Dashboards and alerts

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Grafana Cloud (free tier) | No storage or dashboards to run ourselves. A local agent pushes the data out, so no inbound ports are needed. | 14-day retention on the free tier is too short for the February interviews. Separate account. Data leaves the machine. |
| SigNoz or OpenObserve | Metrics, logs and traces in one product, with dashboards and alerts in one interface. | SigNoz needs ClickHouse and at least 4 GB allocated to Docker. Its Windows guide specifies native Docker Engine in WSL2. For OpenObserve logs in Grafana, we would install an extra plugin. |
| **Grafana with Grafana-managed alerts** | **Prometheus and Loki are built-in data sources. Ready-made Spring Boot dashboards to import. Built-in alerting sends emails without an extra container.** | **One more container. Email requires SMTP. Alerts stop if Grafana is down.** |
| Prometheus rules + Alertmanager | Alerts keep working even if Grafana is down. | One more container and more setup (configure Alertmanager, connect Prometheus to it and write rules in Prometheus). |
| Prometheus web interface | Built into Prometheus, no extra container. Any query can be shown as a table or a graph. | Meant for ad-hoc queries and debugging. No shared dashboards or alert emails from the web page itself. |

**Decision: Grafana.** See [ADR 9001](../adr/tools/9001-prometheus-grafana-loki-observation.md).

## 61. Resource monitoring

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **cAdvisor** | **Per-container CPU and memory in Prometheus format, shown in Grafana next to the response times.** | **One more container. The standard Docker setup uses privileged access and host mounts. Setup problems were reported with older versions on Docker Desktop under WSL2.** |
| Telegraf (fallback) | Reads container metrics via the Docker API and exposes them to Prometheus. | We must configure Docker input and Prometheus output plugins. |
| Alloy with cAdvisor | One Alloy instance can collect logs and container metrics, saving a container. | Requires Alloy earlier and extra configuration to forward metrics. Both depend on Alloy. The cAdvisor component runs only on Linux. |
| Beszel | Lightweight. Per-container CPU, memory and network history. Built-in alerts. | Two containers (hub and agent). The community Beszel Metrics Exporter adds a third for Prometheus and may break after Beszel updates. |
| Node Exporter | Detailed metrics of the whole Linux host. | No per-container numbers. With access to the WSL2 host, it measures the Linux environment, not the whole Windows PC. |
| docker stats by hand | Built into Docker, no setup. Per-container CPU, memory, network and disk use. | Shows only current values (live or one snapshot). No recorded history for the performance report. |

**Decision: cAdvisor.** See [ADR 9001](../adr/tools/9001-prometheus-grafana-loki-observation.md).

## 62. Logs

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Grafana Cloud (free tier) | No storage or dashboards to run ourselves. A local agent pushes the data out, so no inbound ports are needed. | 14-day retention on the free tier is too short for the February interviews. Separate account. Data leaves the machine. |
| SigNoz or OpenObserve | Metrics, logs and traces in one product, with dashboards and alerts in one interface. | SigNoz needs ClickHouse and at least 4 GB allocated to Docker. Its Windows guide specifies native Docker Engine in WSL2. For OpenObserve logs in Grafana, we would install an extra plugin. |
| **Loki + Grafana Alloy** | **Logs kept after containers are replaced. Built into Grafana, next to the metrics, without a plugin.** | **Two more containers. Loki indexes labels rather than log text, so text searches may be slower. Restricting Alloy's access to the Docker API requires additional configuration.** |
| VictoriaLogs | Full-text search. Uses less RAM and disk than Loki according to its makers' benchmarks. | Grafana needs a plugin for VictoriaLogs. |
| Dozzle | Lightweight web view of all container logs, live, with filters. One container. | Stores no logs of its own. History depends on what Docker keeps. |
| Docker logs | No setup, no extra container. Can filter by time. | No independent archive. We must collect and search the available logs across backend copies ourselves. |
| Elastic Stack or OpenSearch | Powerful full-text search. | Elastic's example uses three Elasticsearch nodes plus Kibana and at least 4 GB of memory for Docker. Both options add a separate interface. |

**Decision: Loki + Grafana Alloy.** See [ADR 9001](../adr/tools/9001-prometheus-grafana-loki-observation.md).
