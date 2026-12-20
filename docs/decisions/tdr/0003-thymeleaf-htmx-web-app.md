# 0003. Build the web app with Thymeleaf and htmx

- Status: accepted
- Date: 2026-12-13
- Categories: [#30 Web app technology](../../tech-stack/05-clients.md#30-web-app-technology)

## Context

We must choose how the web screens for customers and staff are built.

- Shared requirements: "Implement a web application and a separate small-device application, such as Android, supported by a shared backend." (p. 1). Both clients talk to the same backend.
- Shared requirements, again: "Deploy the backend, web application serving layer, and locally operated supporting services using Docker containers." (p. 2). We read this as two applications, the backend and the web app, although the text does not strictly require it.
- What matters most: keeping the web application simple to develop, test and deploy, and avoiding a separate frontend build process by making use of the existing Spring Boot stack.
- Dependencies: the backend architecture and API style (category 14 in [02-backend.md](../../tech-stack/02-backend.md)). The web application uses the same REST API as the mobile application.

## Decision

We use Thymeleaf and htmx for the web application. Thymeleaf renders HTML pages on the server, and htmx updates parts of a page without reloading the whole page.

The web app is its own Spring Boot application, in its own folder and its own container. It gets all its data from the backend through the REST API ([ADR 0003](../adr/0003-rest-api.md)) and has no business rules and no database access.
Besides our reading of the shared requirements, we prefer two applications because:

- the business rules stay in one place, behind one API,
- the pages can be developed and tested against a fake backend, so we can work in parallel,
- each application can be released and scaled on its own.

- Compared with typical React, Angular and Vue setups, we avoid a separate frontend build process and the additional Node.js and npm toolchain.
- Compared with Next.js, we do not need another server-side framework, since we already use Spring Boot.
- Compared with Vaadin Flow, we can work directly with HTML templates without depending on Vaadin-specific Java UI components.

## Alternatives considered

| Option | Advantages | Disadvantages |
|---|---|---|
| **Thymeleaf + htmx** | **Stays in Java and Spring, and Spring Boot configures Thymeleaf automatically. No separate frontend build process is needed.** | **The web app is a second Spring Boot application to run, and each page needs a call to the backend.** |
| Thymeleaf + htmx inside the backend | One application and one Docker image; the login needs no extra step. | Pages and business rules share one application, so they are easier to mix. The two could not be released or scaled separately. |
| React + TypeScript | A single-page app in the browser that uses the same REST API as the mobile app. | In our proposed setup, it requires a separate npm build, frontend unit tests and coverage reporting, and additional CSRF configuration. The team has no previous experience with React. |
| Angular or Vue | Both can use the same REST API as the mobile app. | Typical setups introduce a separate frontend build process. |
| Next.js (React framework) | One of the frameworks React recommends for new apps. | Built for full-stack web applications. Our backend is already the Spring application, so we do not need its additional server-side features. |
| Vaadin Flow | The whole interface can be written in Java. | Depends on Vaadin-specific UI components. Its own browser testing tool, TestBench, requires a commercial licence. |

## Consequences

- The web app has its own Docker image and is released, deployed and scaled separately from the backend.
- The business logic stays in the backend, and the web and Android apps use it through the same REST API.
- The login stays in the backend ([TDR 0016](0016-spring-session-jdbc-authentication.md)): the web app must pass on the user's session and CSRF token with every call. We build and test this first, because every page depends on it.
