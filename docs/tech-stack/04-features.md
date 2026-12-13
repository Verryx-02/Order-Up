# Features

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**                | **What it means for Order Up**                                                                                                                                      | **Required by** | **Tool**     |
| ------ | --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------- | ------------ |
| **22** | Authentication and sessions | Registration, login, password change and email recovery, roles, and how the backend remembers who is logged in, for browser and app, across several backend copies. | A, S            | Spring Security + Spring Session JDBC |
| **23** | Live updates                | How new orders reach the kitchen board and notifications reach customers without reloading, consistently across staff and backend copies.                           | A               | Polling |
| **24** | LLM integration library     | The code layer that sends questions to the model and lets it call our functions (search menu, check stock), so it cannot invent dishes.                             | A               | Spring AI    |
| **25** | LLM provider                | Which model answers the menu assistant: a hosted service or a model on your own machine.                                                                            | A               | Hosted model |
| **26** | LLM failure handling        | Timeouts and retries so that ordering keeps working when the model is slow or down.                                                                                 | S               |              |
| **27** | LLM evaluation              | A repeatable check of the assistant's suggestions with representative questions against the rules: real dishes, prices, stock, allergens.                           | S               |              |
| **28** | Payment simulation          | Fake online payment with failures, duplicate confirmations, late payments and refunds.                                                                              | A               | Stripe sandbox + Mockito |
| **29** | Test mailbox                | Where password-recovery emails arrive in demos and tests.                                                                                                           | A               | Mailpit |

## 22. Authentication and sessions

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Spring Security + Spring Session JDBC** | **Ends the session on the server; every backend copy finds the session; uses the database we already have, so no new database or container** | **One database lookup per request; Android app must keep the session cookie and fetch a CSRF token; we write the password-reset flow** |
| Spring Security + JWT tokens | Nothing stored on the server; any copy accepts the token; no CSRF handling on Android (our reasoning: the app adds the token itself, so no browser sends it automatically) | A token works until it expires; to end logins on the server, the server must keep a list of cancelled tokens and check it on every request ("JWT denylist"), so it stores login data after all |
| Keycloak (separate login server) | Login pages, reset emails and roles ready-made | A second system and container to run and configure; staff roles live in Keycloak, so our backend must call Keycloak to change them |
| Sticky sessions at the reverse proxy | Each backend copy keeps its own sessions in memory; nothing shared needed | The reverse proxy always sends a user to the same backend copy. Our conclusion: when that copy is stopped, its users are logged out |

**Decision: Spring Security + Spring Session JDBC.** See [ADR 4001](../adr/tools/4001-spring-session-jdbc-authentication.md).

## 23. Live updates

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Polling every few seconds** | **Every backend copy can answer, because the state comes from the database; no broadcast, no extra container, no extra library; normal short requests, so no browser connection limit; tested like any other request** | **A delay of a few seconds; more requests than strictly needed, also when nothing has changed** |
| SSE + PostgreSQL LISTEN/NOTIFY | Changes arrive immediately; no extra container; browsers reconnect by themselves | Needs a broadcast between backend copies, which we must write ourselves with the database's NOTIFY, with little help from the Java driver; the mobile app needs an extra SSE library (add-on code); without HTTP/2 a browser keeps at most 6 SSE connections open to one website across all its tabs; changes sent while an app is disconnected are missed, so it must reload the state after reconnecting (our conclusion) |
| SSE + Redis | Changes arrive immediately; Redis passes the changes between backend copies | Extra container (a Redis server); the mobile app needs an extra SSE library; the same 6-connection browser limit |
| WebSocket (STOMP) + message broker | Changes arrive immediately; messages in both directions (not needed by us) | Needs a message broker (a separate program that delivers messages to the right receivers): Spring's built-in one keeps its subscriptions in memory and "is not suitable for clustering", that is, for several copies of our app, so we would need an external broker such as RabbitMQ, an extra container; the most complex option |

**Decision: Polling.** See [ADR 4002](../adr/tools/4002-polling-live-updates.md).

## 24. LLM integration library

| Option                               | Advantages                                                                                                                                | Disadvantages                                                  |
| ------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------- |
| Spring AI                            | Spring-native; tool calling, so the model asks our code for dishes and stock; several providers behind one interface; built-in evaluators | Fast-moving project; its version must match Spring Boot's      |
| LangChain4j                          | Mature Java library with many providers and a Spring Boot starter                                                                         | Looser integration with Spring                                 |
| The provider's own SDK or plain HTTP | Full control; fewest dependencies                                                                                                         | Tied to one provider; you write the tool-calling loop yourself |

## 25. LLM provider

| Option                                                       | Advantages                                                      | Disadvantages                                                                                                            |
| ------------------------------------------------------------ | --------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| Hosted model (OpenAI, Anthropic, Google, Mistral and others) | Best answers and most reliable tool calling; no hardware needed | Costs per request; API key to protect; data leaves your machine; free tiers and student credits vary and must be checked |
| Local model with Ollama                                      | No cost per request; works offline; data stays local            | Needs a strong machine (GPU, RAM); weaker answers and tool calling; slower                                               |
| Local in development, hosted in demos                        | Cheap development                                               | Behaviour differs between environments                                                                                   |

## 26. LLM failure handling

The requirement is mostly a design rule: ordering must never depend on the assistant. The tools only add timeouts and retries.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Spring Framework 7 built-ins (`@Retryable`, `@ConcurrencyLimit`) + HTTP timeouts | Already part of Spring; no new library | No circuit breaker |
| Resilience4j | Circuit breaker, timeouts and rate limits, with Spring Boot integration | One more library and its configuration |
| Hand-written try/catch with an "assistant unavailable" message | Simple and clear | Easy to miss a path; no back-off |

## 27. LLM evaluation

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| JUnit "golden set": a fixed list of customer questions, each answer checked by rules (dishes exist, total under budget, no unavailable items, no allergen claims) | Repeatable; fits the existing tests; checks are rules, not opinions | Calls the real model, so it costs money and varies slightly; run it as a separate job, not on every pull request |
| Spring AI evaluators (an LLM judges the answer) | Can judge relevance of free text | An LLM judging an LLM is less deterministic |
| promptfoo | Dedicated evaluation tool; compares prompts and models with reports | Node.js tool outside the Java stack |

In the normal pipeline a fake model keeps the tests fast, free and deterministic.

## 28. Payment simulation

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Stripe sandbox + Mockito** | **Hosted checkout, test cards and simulated refunds. Mockito lets tests control gateway responses and verify calls.** | **Requires connectivity, credentials and webhook handling. Live event timing is harder to control. Mocks cannot verify Stripe compatibility.** |
| In-process simulator | Offline demos. Can trigger failures, late events and duplicates on demand. No extra container. | We maintain the payment step, state and restricted controls. Scenarios we overlook may go untested. |
| Separate simulator | Same control, plus independent restarts and network failure testing. | Adds a service to build, deploy and configure. We still maintain the simulation. |
| PayPal sandbox | Provider checkout and negative testing for selected errors. | Also needs external access and credentials. No identified requirement favours it over Stripe. |
| stripe-mock | Local checks of Stripe API request formats. | Stateless and cannot reproduce selected failures. Insufficient for complete payment workflows. |

**Decision: Stripe sandbox + Mockito.** See [ADR 4003](../adr/tools/4003-stripe-sandbox-mockito-payments.md).

## 29. Test mailbox

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Mailpit** | **Web inbox with search; REST API for tests; Docker images** | **One more container to run** |
| GreenMail | Runs inside JUnit tests or as a Docker image | Its website describes no web inbox; its API focuses on administrative tasks like purging mails or adding users |
| MailHog | Web inbox and an HTTP API for reading messages, like Mailpit | No longer maintained |
| Real mail account | Real delivery | Could send mail to real people; a password to protect; not needed, a local test mailbox is sufficient (assignment) |

**Decision: Mailpit.** See [ADR 4004](../adr/tools/4004-mailpit-test-mailbox.md).
