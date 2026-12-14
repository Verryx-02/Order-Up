# 2003. REST with JSON as the API style

- Status: accepted
- Date: 2026-12-12
- Categories: [#14 API style](../../tech-stack/02-backend-architecture.md#14-api-style)

## Context

One backend ([ADR 0001](0001-modular-monolith.md)) serves the web and Android clients, which need essentially the same data.

What matters most is simplicity, and generating documentation and client code for both apps from one API description.

## Decision

We use **REST with JSON** over HTTP between the clients and the backend.

## Alternatives considered

| Option | Advantages | Disadvantages |
| ------ | ---------- | ------------- |
| **REST with JSON** | Simplest; Works from browser and Android; Easy to test; Best tooling for documentation and client generation (OpenAPI); Familiar | Complex view may need several requests |
| GraphQL | The client asks for exactly the data it needs, in one request | New to the team; does not fit the OpenAPI tooling |

## Consequences

- **The backend stays stateless**: Fits scaling behind the reverse proxy, any backend copy can serve any request.
- **API changes need care**: The Android app is installed on devices and is not updated together with the backend, and a rolling update. Changes to existing endpoints should therefore be backward compatible.
