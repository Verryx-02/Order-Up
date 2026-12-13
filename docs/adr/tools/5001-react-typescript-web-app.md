# 5001. Build the web app with React and TypeScript

- Status: accepted
- Date: 2026-12-13
- Categories: [#30 Web app technology](../../tech-stack/05-clients.md#30-web-app-technology)

## Context

We must choose how the web screens for customers and staff are built.

- Shared requirements: "Implement a web application and a separate small-device application, such as Android, supported by a shared backend." (p. 1). Both clients talk to the same backend, so ideally they use the same API.
- What matters most: one API for both the web app and the mobile app, and a widely used tool, so help and examples are easy to find.
- Dependencies: the API style (category 14 in [02-backend-architecture.md](../../tech-stack/02-backend-architecture.md), proposed REST). Proposals in other sections, such as code analysis (ADR 6006) and Docker image build (category 46 in [07-pipeline-and-releases.md](../../tech-stack/07-pipeline-and-releases.md)), depend on this choice and must follow it.

## Decision

We use React with TypeScript, as a separate single-page web app that calls the same REST API as the mobile app.
Compared with Thymeleaf + htmx, the backend needs only one API for both clients.
Compared with Angular, Vue and Vaadin, React is much more widely used.
Compared with Next.js, which React recommends for new apps, we need only the browser part, because our backend is the Spring application.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **React + TypeScript** | **Used by 41.5% of developers in the Stack Overflow 2026 survey, more than Angular, Vue or Vaadin; a single-page app in the browser that uses the same REST API as the mobile app. React's docs allow building without a framework when an app has constraints not well served by existing frameworks** | **Its own npm toolchain and build step, so a second ecosystem next to Java, and in our setup its own Docker image; the team has to adapt to JavaScript, TypeScript and React** |
| Next.js (React framework) | The first framework React recommends for new apps | Built for full-stack web applications; our backend is already the Spring application, so its server features would duplicate it |
| Thymeleaf + htmx | Stays in Java and Spring: a server-side Java template engine that Spring Boot configures automatically, with the templates inside the backend project, so web app and backend deploy as one | With htmx the server responds with HTML, not JSON, so the backend serves HTML for the web app besides the JSON API for the mobile app |
| Angular or Vue | Can use the same REST API as the mobile app: Angular has a client HTTP API for talking to the backend; Vue builds single-page apps like React | Less used than React, 16.0% and 17.2%; both need Node.js and npm, the same second ecosystem as React |
| Vaadin Flow | Whole interface written in Java | Not in the survey's list; its own browser-test tool, TestBench, needs a commercial subscription |

## Consequences

- The web app is its own folder in the repository, with its own build (npm) and its own Docker image.
- The team has to adapt to React and TypeScript.
