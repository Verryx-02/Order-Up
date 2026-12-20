# 0016. Keep logins as sessions in our database with Spring Security and Spring Session JDBC

- Status: accepted
- Date: 2026-12-12
- Categories: [#22 Authentication and sessions](../../tech-stack/10-features.md#22-authentication-and-sessions)

## Context

Users log in from the web app and the Android app, and the backend must recognise them on every request.

- Assignment: customers "log in, log out", managers "assign staff roles", and users "change their password and recover a forgotten password".
- Shared requirements: "Both must provide registration and login" (p. 1). "…demonstrate deployment and manual scaling with this setup" (p. 2). With several backend copies, every copy must recognise a logged-in user.
- Good practice (OWASP): logout must end the session on the server, and the session must be renewed after a password or permission change; after a password change, the application should offer to end the user's other sessions (ASVS 3.3.3).
- Background, two ways to remember a login: (1) a token: a signed pass the app sends with every request; the server stores nothing, but cannot take a token back before it expires. (2) a session: a record on the server, of which the app gets only a random ID (in a cookie); deleting the record ends the session on the server.
- What matters most: logout ends the session on the server (good practice above), so a copied token or a removed staff role cannot keep working; every backend copy recognises the user; no extra container and no second login system.
- Dependencies: the backend framework (category 11, Spring Boot), the database (category 17, PostgreSQL) and the client technologies (section 05). The web app is a separate application between the browser and the backend ([TDR 0003](0003-thymeleaf-htmx-web-app.md)).

## Decision

We use Spring Security with sessions stored in our database (Spring Session JDBC) for both apps, because it ends the session on the server and works with every backend copy without extra code, extra container or second login system.

Spring Security does the login, password hashing, role checks and CSRF protection (CSRF: another website makes your browser send a request to our site, and the browser adds our session cookie automatically). The JWT option uses Spring Security too; the difference comes from Spring Session JDBC.

Login, sessions and role checks stay in the backend. The web app only forwards the user's session cookie and CSRF token, in one shared place in its code, and keeps no session of its own. Logging out therefore ends the session everywhere, and we can run several copies of the web app.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Spring Security + Spring Session JDBC** | **Ends the session on the server; every backend copy finds the session; uses the database we already have, so no new database or container** | **One database lookup per request; the web app must forward the session cookie and the CSRF token; the Android app must keep the session cookie and fetch a CSRF token; we write the password-reset flow** |
| Spring Security + JWT tokens | Nothing stored on the server; any copy accepts the token; no CSRF handling on Android (our reasoning: the app adds the token itself, so no browser sends it automatically) | A token works until it expires; to end logins on the server, the server must keep a list of cancelled tokens and check it on every request ("JWT denylist"), so it stores login data after all |
| Keycloak (separate login server) | Login pages, reset emails and roles ready-made | A second system and container to run and configure; staff roles live in Keycloak, so our backend must call Keycloak to change them |
| Sticky sessions at the reverse proxy | Each backend copy keeps its own sessions in memory; nothing shared needed | The reverse proxy always sends a user to the same backend copy. Our conclusion: when that copy is stopped, its users are logged out |

## Consequences

- Spring Session needs two tables in our database. Their creation script goes into our schema migrations (#19). Spring Session provides the script and deletes expired sessions every minute.
- After a password change or reset, the backend deletes all sessions of that user, so every device must log in again. ASVS 3.3.3 only asks to offer this; we do it automatically, which is simpler and stricter.
- When a manager removes a staff role, the backend ends that user's sessions, because Spring Security stores the login, including the user's roles, in the session.
- The web app puts the backend's CSRF token in its forms and htmx requests. When the backend answers that the user is not logged in, the web app shows the login page.
- Tests cover login, logout and a refused role through the web app, because a mistake in forwarding would affect every page.
- The Android app first calls `/csrf` to get a CSRF token (a secret value) and sends it with every request that changes data.
