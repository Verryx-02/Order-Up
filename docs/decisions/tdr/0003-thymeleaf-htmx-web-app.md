# 0003. Build the web app with Thymeleaf and htmx

- Status: accepted
- Date: 2026-12-13
- Categories: [#30 Web app technology](../../tech-stack/05-clients.md#30-web-app-technology)

## Context

We must choose how the web screens for customers and staff are built.

- Shared requirements: "Implement a web application and a separate small-device application, such as Android, supported by a shared backend." (p. 1). Both clients talk to the same backend.
- What matters most: keeping the web application simple to develop, test and deploy, and avoiding a separate frontend build process by making use of the existing Spring Boot stack.
- Dependencies: the backend architecture and API style (category 14 in [02-backend.md](../../tech-stack/02-backend.md)). The web application must work alongside the REST API used by the mobile application.

## Decision

We use Thymeleaf and htmx for the web application. Thymeleaf renders HTML pages on the server, and htmx updates parts of a page without reloading the whole page.

- Compared with typical React, Angular and Vue setups, we avoid a separate frontend build process and the additional Node.js and npm toolchain.
- Compared with Next.js, we do not need another server-side framework, since we already use Spring Boot.
- Compared with Vaadin Flow, we can work directly with HTML templates without depending on Vaadin-specific Java UI components.

## Alternatives considered

| Option | Advantages | Disadvantages |
|---|---|---|
| **Thymeleaf + htmx** | **Stays in Java and Spring. Spring Boot configures Thymeleaf automatically, with the templates inside the backend project, so the web app and backend deploy as one. No separate frontend build process is needed.** | **With htmx, the server responds with HTML, so the backend serves HTML for the web app besides the JSON API for the mobile app.** |
| React + TypeScript | A single-page app in the browser that uses the same REST API as the mobile app. | In our proposed setup, it requires a separate npm build, frontend unit tests and coverage reporting, a separate Docker image and additional CSRF configuration. The team has no previous experience with React. |
| Angular or Vue | Both can use the same REST API as the mobile app. | Typical setups introduce a separate frontend build process. |
| Next.js (React framework) | One of the frameworks React recommends for new apps. | Built for full-stack web applications. Our backend is already the Spring application, so we do not need its additional server-side features. |
| Vaadin Flow | The whole interface can be written in Java. | Depends on Vaadin-specific UI components. Its own browser testing tool, TestBench, requires a commercial licence. |

## Consequences

- The web app is part of the Spring Boot application and is deployed together with the backend.
- Thin controllers return HTML for the web app and JSON for the mobile app. Both use the same business logic.