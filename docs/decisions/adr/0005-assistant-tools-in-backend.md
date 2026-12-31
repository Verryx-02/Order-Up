# 0005. Menu assistant tools run inside the backend

- Status: accepted, updated by [ADR 0008](0008-availability-module.md)
- Date: 2026-12-13
- Categories: [#26 LLM actuators](../../tech-stack/04-llm-assistant.md#26-llm-actuators)

## Context

The menu assistant must base its suggestions on the actual menu, the allowed customizations and the ingredient availability after existing reservations. The model gets this data by calling tools: functions in our code that return dishes, recipes and availability. They can run inside the backend or in a separate MCP server.

What matters most is keeping the modular monolith's boundaries, with availability computed in one place.

## Decision

We implement the tools as **Spring AI tools inside the assistant module**, calling the inbound ports of the other modules.

## Alternatives considered

| Option | Advantages | Disadvantages |
| ------ | ---------- | ------------- |
| **Spring AI tools in the backend** | Tools, prompt and validator ship and are evaluated together; Can later be exposed through Spring AI's MCP server starter | A tool change means redeploying the backend; Only our own assistant can use the tools |
| Separate MCP server | New or changed tools without redeploying the chat agent; Tools reusable by other agents and clients | A second deployable, pipeline and service-to-service authentication; Easy to break module boundaries (by reading the database directly and duplicating the availability rule); Tool changes reach the assistant without running the evaluation |

## Consequences

- **No new deployable**: The assistant ships with the backend, through the normal pull request, pipeline and release.
- **Boundaries stay enforced**: Tools call only inbound ports, and availability is computed only by inventory; the [module boundary checks](../../tech-stack/02-backend.md#13-module-boundary-checks) catch any shortcut.
- **Tool changes are evaluated**: Tool names and descriptions steer the model, so every tool change runs the LLM golden set ([#27](../../tech-stack/04-llm-assistant.md#27-llm-evaluation)).
