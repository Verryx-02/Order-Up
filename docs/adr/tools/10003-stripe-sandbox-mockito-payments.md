# 10003. Take online payments through the Stripe sandbox, tested with Mockito

- Status: accepted
- Date: 2026-12-13
- Categories: [#28 Payment simulation](../../tech-stack/10-features.md#28-payment-simulation)

## Context

Customers can pay on collection or online. This decision covers simulated online payments. No real money changes hands.

- Assignment, payment workflow: track payment separately from preparation. Online orders require confirmed payment before preparation starts. Collection staff record payment on collection through a separate approval path.
- Assignment, late payment: expire unpaid online orders at the visible deadline and release unused stock and capacity. A late success must trigger a simulated refund or staff resolution without reopening the order.
- Shared requirements, tests (p. 1): include failure cases, keep tests independent and repeatable, and avoid timing assumptions. Performance tests cover ordinary and peak workloads.
- Shared requirements, deployment (p. 2): local servers are sufficient.
- Lectures: the core defines the PaymentGateway port (1c, p. 23). Dependency injection supplies an adapter (1b, p. 42). A fake is a lightweight working implementation (2a, p. 101). Mockito can instead supply a mock with predefined responses and verify calls.
- Stripe's testing guidance: use simulated responses for routine automated tests. Occasional sandbox checks can verify the integration. Stripe discourages sandbox load tests because rate limits can distort results.
- What matters most: reuse a realistic checkout, reproduce required failures reliably and limit the custom software our three-person team must maintain.
- Timing: tests can advance a controlled clock past the deadline and deliver the same success twice. This demonstrates the late-payment rule without waiting for a real webhook.
- Dependencies: the backend creates checkout sessions. Both clients must support checkout and return to the app. A webhook handler verifies Stripe's signature and translates events into Order Up payment updates.

## Decision

We propose Stripe Checkout in a sandbox for online payments and Mockito for isolated tests. Order Up uses a Stripe adapter through PaymentGateway.
Compared with our own simulator, Stripe lets us demonstrate card declines and refunds with an existing checkout and API, instead of building and maintaining the payment step and simulation controls ourselves. We accept the external dependency and the weaker control over live event timing, because Mockito lets tests force a gateway failure or verify that Order Up requests a refund only once, directly in our application.
Order Up retains responsibility for preparation, expiry, cancellation eligibility and refund decisions.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Stripe sandbox + Mockito** | **Hosted checkout, test cards and simulated refunds. Mockito lets tests control gateway responses and verify calls.** | **Requires connectivity, credentials and webhook handling. Live event timing is harder to control. Mocks cannot verify Stripe compatibility.** |
| In-process simulator | Offline demos. Can trigger failures, late events and duplicates on demand. No extra container. | We maintain the payment step, state and restricted controls. Scenarios we overlook may go untested. |
| Separate simulator | Same control, plus independent restarts and network failure testing. | Adds a service to build, deploy and configure. We still maintain the simulation. |
| PayPal sandbox | Provider checkout and negative testing for selected errors. | Also needs external access and credentials. No identified requirement favours it over Stripe. |
| stripe-mock | Local checks of Stripe API request formats. | Stateless and cannot reproduce selected failures. Insufficient for complete payment workflows. |

## Consequences

- Keep secret keys on the server. Use a reachable webhook endpoint or Stripe CLI forwarding locally. Limit any necessary CSRF exemption to that endpoint.
- Handle repeated confirmations idempotently. Check event IDs and payment state so a duplicate cannot trigger another refund and a valid retry is not ignored. Simulate refunds for eligible paid cancellations.
- For load tests, substitute Stripe calls in the deployed backend. A Mockito mock in a unit test does not affect a separate server. Document simulated delays in the testing plan.
