# Features

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**                | **What it means for Order Up**                                                                                                                                      | **Required by** | **Tool**     |
| ------ | --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------- | ------------ |
| **22** | Authentication and sessions | Registration, login, password change and email recovery, roles, and how the backend remembers who is logged in, for browser and app, across several backend copies. | A, S            | Spring Security + Spring Session JDBC |
| **23** | Live updates                | How new orders reach the kitchen board and notifications reach customers without reloading, consistently across staff and backend copies.                           | A               | Polling |
| **28** | Payment simulation          | Fake online payment with failures, duplicate confirmations, late payments and refunds.                                                                              | A               | Stripe sandbox + Mockito |
| **29** | Test mailbox                | Where password-recovery emails arrive in demos and tests.                                                                                                           | A               | Mailpit |

## 22. Authentication and sessions

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Spring Security + Spring Session JDBC** | **Ends the session on the server; every backend copy finds the session; uses the database we already have, so no new database or container** | **One database lookup per request; Android app must keep the session cookie and fetch a CSRF token; we write the password-reset flow** |
| Spring Security + JWT tokens | Nothing stored on the server; any copy accepts the token; no CSRF handling on Android (our reasoning: the app adds the token itself, so no browser sends it automatically) | A token works until it expires; to end logins on the server, the server must keep a list of cancelled tokens and check it on every request ("JWT denylist"), so it stores login data after all |
| Keycloak (separate login server) | Login pages, reset emails and roles ready-made | A second system and container to run and configure; staff roles live in Keycloak, so our backend must call Keycloak to change them |
| Sticky sessions at the reverse proxy | Each backend copy keeps its own sessions in memory; nothing shared needed | The reverse proxy always sends a user to the same backend copy. Our conclusion: when that copy is stopped, its users are logged out |

**Decision: Spring Security + Spring Session JDBC.** See [ADR 10001](../adr/tools/10001-spring-session-jdbc-authentication.md).

## 23. Live updates

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Polling every few seconds** | **Every backend copy can answer, because the state comes from the database; no broadcast, no extra container, no extra library; normal short requests, without keeping a connection occupied between updates; tested like any other request** | **A delay of a few seconds; more requests than strictly needed, also when nothing has changed** |
| SSE + PostgreSQL LISTEN/NOTIFY | Changes arrive immediately; no extra container; browsers reconnect by themselves | Needs a broadcast between backend copies, which we must write ourselves with the database's NOTIFY, with little help from the Java driver; the mobile app needs an extra SSE library (add-on code); without HTTP/2 a browser keeps at most 6 SSE connections open to one website across all its tabs; changes sent while an app is disconnected are missed, so it must reload the state after reconnecting (our conclusion) |
| SSE + Redis | Changes arrive immediately; Redis passes the changes between backend copies | Extra container (a Redis server); the mobile app needs an extra SSE library; the same 6-connection browser limit |
| WebSocket (STOMP) + message broker | Changes arrive immediately; messages in both directions (not needed by us) | Needs a message broker (a separate program that delivers messages to the right receivers): Spring's built-in one keeps its subscriptions in memory and "is not suitable for clustering", that is, for several copies of our app, so we would need an external broker such as RabbitMQ, an extra container; the most complex option |

**Decision: Polling.** See [ADR 10002](../adr/tools/10002-polling-live-updates.md).

## 28. Payment simulation

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Stripe sandbox + Mockito** | **Hosted checkout, test cards and simulated refunds. Mockito lets tests control gateway responses and verify calls.** | **Requires connectivity, credentials and webhook handling. Live event timing is harder to control. Mocks cannot verify Stripe compatibility.** |
| In-process simulator | Offline demos. Can trigger failures, late events and duplicates on demand. No extra container. | We maintain the payment step, state and restricted controls. Scenarios we overlook may go untested. |
| Separate simulator | Same control, plus independent restarts and network failure testing. | Adds a service to build, deploy and configure. We still maintain the simulation. |
| PayPal sandbox | Provider checkout and negative testing for selected errors. | Also needs external access and credentials. No identified requirement favours it over Stripe. |
| stripe-mock | Local checks of Stripe API request formats. | Stateless and cannot reproduce selected failures. Insufficient for complete payment workflows. |

**Decision: Stripe sandbox + Mockito.** See [ADR 10003](../adr/tools/10003-stripe-sandbox-mockito-payments.md).

## 29. Test mailbox

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Mailpit** | **Web inbox with search; REST API for tests; Docker images** | **One more container to run** |
| GreenMail | Runs inside JUnit tests or as a Docker image | Its website describes no web inbox; its API focuses on administrative tasks like purging mails or adding users |
| MailHog | Web inbox and an HTTP API for reading messages, like Mailpit | No longer maintained |
| Real mail account | Real delivery | Could send mail to real people; a password to protect; not needed, a local test mailbox is sufficient (assignment) |

**Decision: Mailpit.** See [ADR 10004](../adr/tools/10004-mailpit-test-mailbox.md).
