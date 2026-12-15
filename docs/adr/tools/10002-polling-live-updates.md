# 10002. Deliver live updates by polling

- Status: accepted
- Date: 2026-12-12
- Categories: [#23 Live updates](../../tech-stack/10-features.md#23-live-updates)

## Context

The kitchen board and the customers' order status must show changes (new orders, status changes, notifications) without the user reloading the page.

- Assignment: "Keep updates consistent when several staff members use the board at once", so a cook's change must reach the other cooks' boards; customers get "in-app notifications for acceptance, delays, readiness, or cancellation", so a staff change must reach the customer's app.
- Shared requirements: "…demonstrate deployment and manual scaling with this setup" (p. 2). With several backend copies, a change made through one copy must reach users who are connected to any copy.
- Background, two ways to get updates: (1) polling: the app asks the backend every few seconds "anything new?". (2) push: the app keeps a connection open and the backend sends each change immediately, one-way (Server-Sent Events, SSE) or in both directions (WebSocket). With push and several backend copies, the copy that handles a change (for example the cook's "ready" click on copy A) must pass it to the copy the customer is connected to (copy B); this is called a broadcast. With polling, the customer's app asks copy B, and copy B reads the current state from the database.
- Which fits us (our reasoning): push brings immediate updates and less load. Neither is needed: neither the assignment nor the shared requirements set a maximum delay, and for one restaurant the extra polling requests are few. A broadcast, on the other hand, means more to build or run, more that can go wrong (missed changes when a copy starts or stops, or when an app reconnects) and harder tests, which is extra work and risk for a team of three.
- What matters most: works with several backend copies without a broadcast; no extra library in the apps; no extra container.
- Dependencies: the backend framework (category 11, proposed Spring Boot) and the client technologies (section 05).

## Decision

We use polling: the web app and the mobile app ask the backend every few seconds for changes (kitchen board, order status, notifications), because it is the only option we considered that meets all three points of "What matters most".
Its price is a delay of a few seconds, which is acceptable because no requirement sets a maximum delay.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Polling every few seconds** | **Every backend copy can answer, because the state comes from the database; no broadcast, no extra container, no extra library; normal short requests, without keeping a connection occupied between updates; tested like any other request** | **A delay of a few seconds; more requests than strictly needed, also when nothing has changed** |
| SSE + PostgreSQL LISTEN/NOTIFY | Changes arrive immediately; no extra container; browsers reconnect by themselves | Needs a broadcast between backend copies, which we must write ourselves with the database's NOTIFY, with little help from the Java driver; the mobile app needs an extra SSE library (add-on code); without HTTP/2 a browser keeps at most 6 SSE connections open to one website across all its tabs; changes sent while an app is disconnected are missed, so it must reload the state after reconnecting (our conclusion) |
| SSE + Redis | Changes arrive immediately; Redis passes the changes between backend copies | Extra container (a Redis server); the mobile app needs an extra SSE library; the same 6-connection browser limit |
| WebSocket (STOMP) + message broker | Changes arrive immediately; messages in both directions (not needed by us) | Needs a message broker (a separate program that delivers messages to the right receivers): Spring's built-in one keeps its subscriptions in memory and "is not suitable for clustering", that is, for several copies of our app, so we would need an external broker such as RabbitMQ, an extra container; the most complex option |

## Consequences

- The polling interval (a few seconds) is a configuration value. Polling requests add load, so the interval is fixed before the performance tests and is part of the measured load.
- Polling answers return only what changed since the app's last request, so they stay small during the rush.
- If immediate updates become a requirement later, SSE can be added; that needs a new ADR.
