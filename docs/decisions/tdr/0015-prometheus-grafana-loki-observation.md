# 0015. Observe Order Up with Actuator, Prometheus, Grafana, cAdvisor and Loki

- Status: accepted
- Date: 2026-12-12
- Categories: [#58 Application metrics](../../tech-stack/09-observation.md#58-application-metrics), [#59 Metrics storage](../../tech-stack/09-observation.md#59-metrics-storage), [#60 Dashboards and alerts](../../tech-stack/09-observation.md#60-dashboards-and-alerts), [#61 Resource monitoring](../../tech-stack/09-observation.md#61-resource-monitoring), [#62 Logs](../../tech-stack/09-observation.md#62-logs)

## Context

We must be able to see how Order Up behaves while it runs, during the performance tests and during releases.

- Shared requirements: Keep the "configuration for … monitoring services" in the project repository (p. 2). "Local servers are sufficient for … monitoring …" (p. 2). "Report response-time distributions, throughput, and error rates alongside resource use." (p. 1)
- Milestone 2: "Operation/Observation up and running" (0 slides, p. 30). Lecture 3a asks for "your release strategy observed through telemetry (make a plan)" and lists "Error rate, latency, resource usage, business metrics" (p. 95).
- Lectures: "Detecting technical and business (drop of orders) issues" (1c slides, p. 72).
- Good practice: when something fails, the logs of all copies of the backend and the web app must be searchable in one place.
- What matters most: standard tools that work with Spring Boot and our Docker deployment and that we can explain in the project interviews, few extra containers, no costs and data kept at least until the February 2027 interviews.
- Limits: we assume everything runs on one machine (Windows PC, Docker inside WSL2), shared with the application and, during load tests, with the load-testing tool.
- Dependencies: this TDR depends on choices made in other sections: the backend framework (category 11, Spring Boot), the web app technology (category 30, also Spring Boot), the production host (category 52), the reverse proxy (category 54) and the test mailbox (category 29). If one changes, we must review this TDR.

## Decision

We propose one stack that can run in our Docker deployment and shows metrics, resource use and logs in a single Grafana.

- Metrics (58): Spring Boot Actuator, together with Micrometer, measures how many requests arrive, how long they take (latency) and how many fail (error rate), plus memory use and database connections. Actuator also provides a health check. The backend and the web app are both Spring Boot applications ([TDR 0003](0003-thymeleaf-htmx-web-app.md)), so both are measured in the same way. In the backend, we add a counter that goes up by one each time a customer submits an order. A sudden drop to zero orders per minute during lunch can show a problem even when no error appears. We chose this combination because Spring Boot configures Micrometer automatically and Prometheus reads the metrics directly.
- Storage (59): Prometheus asks every copy of the backend and the web app, cAdvisor and, if supported, the reverse proxy for their numbers at regular intervals and stores them over time. We chose it because we can use Spring Boot's Prometheus setup and Grafana's Prometheus queries directly, without checking compatibility with another database.
- Dashboards and alerts (60): Grafana shows the metrics as graphs on dashboards. For orders per minute, we build a dashboard ourselves. We chose Grafana because Prometheus and Loki are built-in data sources and Grafana sends alerts by email to the test mailbox without a separate alerting container, for example, when the error rate goes above target.
- Resources (61): cAdvisor measures how much CPU and memory each container uses, for example, each copy of the backend and the web app, the database and the monitoring tools themselves. We chose standalone cAdvisor because Prometheus collects these numbers directly, without configuring a general-purpose collector or introducing Alloy before Milestone 2.
- Logs (62): Grafana Alloy collects the logs of all containers and sends them to Loki, which stores them. We chose Loki because the logs can be searched in the same Grafana as the metrics without an extra plugin, even after a container has been replaced. The backend and the web app write their logs in a structured format (JSON). Loki and Alloy are set up for Milestone 2. Until then, the logs can be read with Docker's own log command.
- Following a request: a page request passes through the web app and the backend. The web app gives each request an ID and sends it with its calls to the backend, and both write it in their logs, so searching the ID in Grafana shows the whole request.
- Tracing (not included for now): it would also show the time spent in each step, but it needs one more tool, and the request ID is enough for two applications. If a module later becomes its own service, we can reconsider tracing.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **58: Spring Boot Actuator + Micrometer** | **Built into Spring Boot, which configures Micrometer automatically. With the registry available, one line of code increments the order counter.** | **Works only with Spring Boot. The Prometheus endpoint must be enabled and exposed internally.** |
| 58: OpenTelemetry | Vendor-neutral. Covers metrics, traces and logs across services in several languages. | More setup and concepts. Spring Boot's own OTLP metrics export still uses Micrometer. We have little need for tracing with only two Java applications. |
| **59: Prometheus** | **Built-in data source in Grafana. We choose how long data is kept.** | **Data only on our one machine, with no replication if its disk fails. Not exact enough for billing, so order and payment records stay in the database.** |
| 59: VictoriaMetrics | Prometheus-compatible. Uses less RAM according to its makers' benchmarks. | Calculated rates can differ from Prometheus, so we must check orders per minute. We expect resource savings to matter mainly at larger scale. |
| 59/60/62: Grafana Cloud (free tier) | No storage or dashboards to run ourselves. A local agent pushes the data out, so no inbound ports are needed. | 14-day retention on the free tier is too short for the February interviews. Separate account. Data leaves the machine. |
| 59/60/62: SigNoz or OpenObserve | Metrics, logs and traces in one product, with dashboards and alerts in one interface. | SigNoz needs ClickHouse and at least 4 GB allocated to Docker. Its Windows guide specifies native Docker Engine in WSL2. For OpenObserve logs in Grafana, we would install an extra plugin. |
| **60: Grafana with Grafana-managed alerts** | **Prometheus and Loki are built-in data sources. Ready-made Spring Boot dashboards to import. Built-in alerting sends emails without an extra container.** | **One more container. Email requires SMTP. Alerts stop if Grafana is down.** |
| 60: Prometheus rules + Alertmanager | Alerts keep working even if Grafana is down. | One more container and more setup (configure Alertmanager, connect Prometheus to it and write rules in Prometheus). |
| 60: Prometheus web interface | Built into Prometheus, no extra container. Any query can be shown as a table or a graph. | Meant for ad-hoc queries and debugging. No shared dashboards or alert emails from the web page itself. |
| **61: cAdvisor** | **Per-container CPU and memory in Prometheus format, shown in Grafana next to the response times.** | **One more container. The standard Docker setup uses privileged access and host mounts. Setup problems were reported with older versions on Docker Desktop under WSL2.** |
| 61: Telegraf (fallback) | Reads container metrics via the Docker API and exposes them to Prometheus. | We must configure Docker input and Prometheus output plugins. |
| 61: Alloy with cAdvisor | One Alloy instance can collect logs and container metrics, saving a container. | Requires Alloy earlier and extra configuration to forward metrics. Both depend on Alloy. The cAdvisor component runs only on Linux. |
| 61: Beszel | Lightweight. Per-container CPU, memory and network history. Built-in alerts. | Two containers (hub and agent). The community Beszel Metrics Exporter adds a third for Prometheus and may break after Beszel updates. |
| 61: Node Exporter | Detailed metrics of the whole Linux host. | No per-container numbers. With access to the WSL2 host, it measures the Linux environment, not the whole Windows PC. |
| 61: docker stats by hand | Built into Docker, no setup. Per-container CPU, memory, network and disk use. | Shows only current values (live or one snapshot). No recorded history for the performance report. |
| **62: Loki + Grafana Alloy** | **Logs kept after containers are replaced. Built into Grafana, next to the metrics, without a plugin.** | **Two more containers. Loki indexes labels rather than log text, so text searches may be slower. Restricting Alloy's access to the Docker API requires additional configuration.** |
| 62: VictoriaLogs | Full-text search. Uses less RAM and disk than Loki according to its makers' benchmarks. | Grafana needs a plugin for VictoriaLogs. |
| 62: Dozzle | Lightweight web view of all container logs, live, with filters. One container. | Stores no logs of its own. History depends on what Docker keeps. |
| 62: Docker logs | No setup, no extra container. Can filter by time. | No independent archive. We must collect and search the available logs across backend copies ourselves. |
| 62: Elastic Stack or OpenSearch | Powerful full-text search. | Elastic's example uses three Elasticsearch nodes plus Kibana and at least 4 GB of memory for Docker. Both options add a separate interface. |

## Consequences

- (58) Actuator's pages contain internal information, so only containers inside our Docker network can reach them. The reverse proxy can use the internal health check.
- (58) Percentile histograms are enabled for HTTP requests, so Grafana shows response-time distributions (p50, p95, p99) for the performance report.
- (59) Prometheus keeps data for 15 days by default. We set retention to cover the first demonstration through the February 2027 interviews and store the data outside the container.
- (60) Grafana's dashboards and data sources are stored as files in the repository. We must configure SMTP and the test mailbox for email alerts.
- (61) We test cAdvisor early on the production host to verify whether it can report CPU and memory per container under WSL2 without privileged mode or direct Docker socket access. If not, we evaluate Telegraf as a fallback.
- (62) The backend creates the request ID itself when a call arrives without one, for example from the Android app.
- (62) Loki does not delete old logs by default. We store them outside the container and set retention to cover the same period as Prometheus.
- (62) Loki and Alloy bring the number of monitoring containers from three to five for Milestone 2. They share CPU, memory and disk space with Order Up.
- (62) We will test collecting container logs through a restricted Docker socket proxy, without giving Alloy direct access to the Docker socket.
