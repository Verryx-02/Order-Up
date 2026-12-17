# 0006. The menu assistant proposes, the backend validates, the customer confirms

- Status: accepted
- Date: 2026-12-13
- Categories: [#26 LLM actuators](../../tech-stack/04-llm-assistant.md#26-llm-actuators)

## Context

The menu assistant must propose only meals that fit recipe quantities, prices, available stock and dietary constraints. It must never invent dishes, substitutions or stock levels, never infer allergen safety from a dish name or missing information, and must ask for confirmation before adding items to the cart ([requirements](../../requirements.md)). Tools ([ADR 0005](0005-assistant-tools-in-backend.md)) give the model the real data, but the model can still misread it, and an instruction in the prompt is no guarantee.

What matters most is enforcing these rules with code that gives the same result every time, since a wrong allergen answer can hurt a customer, and showing the same proposals in the web and Android apps.

## Decision

The LLM **only proposes; the backend validates and the customer confirms**:

- **Read-only tools**: Tools only read menu, recipe and availability data.
- **Structured proposal**: The model answers with dish IDs, customizations or substitutions, an explanation and the unresolved dietary questions (Spring AI structured output).
- **Validation**: Before the proposal is returned, a validator checks every item: the dish exists, each substitution is permitted, the ingredients are available after existing reservations, prices come from the menu, and allergen statements come only from structured dish data. Missing data becomes an unresolved question, never "safe". Failing items are removed and marked as removed.
- **Confirmation**: The client shows the validated proposal; confirming calls the normal cart API, and checkout rechecks stock as for any cart.

## Alternatives considered

| Option | Advantages | Disadvantages |
| ------ | ---------- | ------------- |
| **Model proposes, backend validates, customer confirms** | Rules enforced by code, testable on every pull request; One cart path for the assistant and normal ordering; Same proposal in both clients | More to build (proposal format, validator, client rendering); The explanation text is still the model's |
| Rules in the prompt only | Simplest to build | No guarantee: a misread dish, price or allergen reaches the customer; Rules cannot be tested deterministically |
| Add-to-cart tool for the model | Fully conversational flow | The model changes data; Confirmation depends on the model following the prompt |

## Consequences

- **Structured dish data**: Dishes need attributes the validator can check, such as allergens, meat-free, spiciness and serving temperature. This answers the open question "which dish attributes are needed?" and affects the [data section](../../tech-stack/03-data.md).
- **Deterministic tests**: The validator is plain Java in the domain, unit-tested on every pull request; the golden set checks the same rules through the whole assistant ([#27](../../tech-stack/04-llm-assistant.md#27-llm-evaluation)).
- **Shared proposal format**: The web and Android apps render the same structured proposal and confirm action, so the format is part of the API they share.
