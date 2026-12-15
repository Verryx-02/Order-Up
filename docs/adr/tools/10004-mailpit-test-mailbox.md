# 10004. Catch test emails with Mailpit

- Status: accepted
- Date: 2026-12-13
- Categories: [#29 Test mailbox](../../tech-stack/10-features.md#29-test-mailbox)

## Context

Password recovery sends an email with a reset link, so we need a place where these emails arrive.
A test mailbox is a small mail server that keeps every email in an inbox instead of delivering it to real people.

- Assignment: "recover a forgotten password through a time-limited, single-use link delivered to their registered email address. A local test mailbox is sufficient for demonstration." This is the requirement for this category.
- What matters most: an inbox we can show in the demo, and a way for automated tests to read the reset link from the email.

## Decision

We use Mailpit, because it is the only option in the table that gives both a web inbox for the demo and an API from which tests can read the emails, while being maintained and keeping the emails in its own inbox instead of delivering them.
GreenMail's website describes no web inbox, MailHog is no longer maintained, and a real mail account could reach real people.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Mailpit** | **Web inbox with search; REST API for tests; Docker images** | **One more container to run** |
| GreenMail | Runs inside JUnit tests or as a Docker image | Its website describes no web inbox; its API focuses on administrative tasks like purging mails or adding users |
| MailHog | Web inbox and an HTTP API for reading messages, like Mailpit | No longer maintained |
| Real mail account | Real delivery | Could send mail to real people; a password to protect; not needed, a local test mailbox is sufficient (assignment) |

## Consequences

- Mailpit is one more container to run. Its inbox shows password-reset links, so it must not be reachable from outside. Mailpit can optionally relay emails to a real mail server; we leave this off.
- The address of the mail server is a configuration value of the backend.
