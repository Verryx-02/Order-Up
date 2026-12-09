# Features

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**                | **What it means for Order Up**                                                                                                                                      | **Required by** | **Tool**     |
| ------ | --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------- | ------------ |
| **22** | Authentication and sessions | Registration, login, password change and email recovery, roles, and how the backend remembers who is logged in, for browser and app, across several backend copies. | A, S            |              |
| **23** | Live updates                | How new orders reach the kitchen board and notifications reach customers without reloading, consistently across staff and backend copies.                           | A               |              |
| **24** | LLM integration library     | The code layer that sends questions to the model and lets it call our functions (search menu, check stock), so it cannot invent dishes.                             | A               | Spring AI    |
| **25** | LLM provider                | Which model answers the menu assistant: a hosted service or a model on your own machine.                                                                            | A               | Hosted model |
| **26** | LLM failure handling        | Timeouts and retries so that ordering keeps working when the model is slow or down.                                                                                 | S               |              |
| **27** | LLM evaluation              | A repeatable check of the assistant's suggestions with representative questions against the rules: real dishes, prices, stock, allergens.                           | S               |              |
| **28** | Payment simulation          | Fake online payment with failures, duplicate confirmations, late payments and refunds.                                                                              | A               |              |
| **29** | Test mailbox                | Where password-recovery emails arrive in demos and tests.                                                                                                           | A               | Mailpit      |

## 22. Authentication and sessions

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Spring Security with server sessions (cookie), stored in the database with Spring Session JDBC | Natural for browsers; logout is immediate; any backend copy finds the session | The Android app must handle cookies; CSRF protection to configure |
| Spring Security with tokens (JWT) for every client | Stateless: any backend copy accepts the token; natural for Android | Logout and revocation are harder; tokens must be stored safely on the device; more concepts |
| Sessions for the web, tokens for the app | Each client gets its natural mechanism | Two mechanisms to configure and test |
| Keycloak (separate identity server) | Login, password-reset emails and roles come ready-made | One more heavy container; "managers assign staff roles" goes through Keycloak's API; less of your own code to show |

## 23. Live updates

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Server-Sent Events (SSE) | One-way push over plain HTTP; browsers reconnect automatically; supported by Spring | With several backend copies, an event created on copy A must reach clients connected to copy B, which needs a broadcast (PostgreSQL LISTEN/NOTIFY or Redis); Android needs a library |
| WebSocket (STOMP) | Two-way and widely used | More complex; same multi-copy problem, usually solved with a message broker such as RabbitMQ |
| Polling every few seconds | Works with any number of backend copies and no extra infrastructure; trivial on Android | A few seconds of delay; more requests |

Two cooks clicking the same order at once is a database problem (optimistic locking), not a push problem; any of these options needs it.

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

| Option                                             | Advantages                                                                       | Disadvantages                                                                                                                                |
| -------------------------------------------------- | -------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| Stripe test mode                                   | Realistic interface and flows                                                    | External account; its notifications must reach your server (public address or Stripe CLI); edge cases are harder to force in automated tests |
| In-house simulator (a module or a small container) | Full control: tests can force failures, duplicates and late payments; no account | You write it                                                                                                                                 |
| PayPal sandbox                                     | Realistic                                                                        | Same issues as Stripe; more complex sandbox                                                                                                  |

## 29. Test mailbox

| Option                   | Advantages                                                  | Disadvantages                                                   |
| ------------------------ | ----------------------------------------------------------- | --------------------------------------------------------------- |
| Mailpit                  | One container; web inbox for demos; API that tests can read | Nothing significant                                             |
| GreenMail                | Mail server embedded in Java tests                          | No convenient inbox for demos                                   |
| MailHog                  | Same idea as Mailpit                                        | No longer maintained                                            |
| Real mail account (SMTP) | Real delivery                                               | Risk of mailing real people; credentials to protect; not needed |
