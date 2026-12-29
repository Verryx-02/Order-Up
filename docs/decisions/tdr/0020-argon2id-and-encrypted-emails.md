# 0020. Hash passwords with Argon2id and encrypt emails

- Status: accepted
- Date: 2026-12-26
- Categories: [#22 Authentication and sessions](../../tech-stack/10-features.md#22-authentication-and-sessions)

## Context

Our database contains the email and the password of every user. Someone who gets a copy of it, for example a stolen backup, must not be able to read the emails or guess the passwords.

- The login itself is decided in [TDR 0016](0016-spring-session-jdbc-authentication.md). This record only says how we save emails and passwords.
- We must find a user by email at every login, and read the email again, for example to show it or to send a message.
- Good practice (OWASP): use Argon2id for passwords, and bcrypt only for old systems. Consider a pepper, a secret that is not in the database.
- What matters most: even when having the whole database, nobody can read an email or guess a password. For that, you always need a secret that is not in the database.

## Decision

We hash the passwords with Argon2id and a pepper, and save the emails only encrypted.

We use three secrets, different from each other, random, 256 bits each. They are files on the server, never in the database or in the repository ([TDR 0011](0011-secrets-without-external-manager.md)):

| Secret | Used for |
| --- | --- |
| `K`, lookup key | Finding a user by email |
| `MK`, master key | Encrypting the emails |
| `π`, pepper | Making the passwords harder to guess |

For a user with the email `e` and the password `p`, the backend saves:

| Saved | How it is made | Why |
| --- | --- | --- |
| `kh` | `HMAC-SHA256(K, lower(e))` | Always the same for the same email, so we can find the user, and nobody can register twice |
| `s`, `n` | Random, new for every email | `s` gives every email its own key; `n` makes the encrypted text always different |
| `c` | `AES-256-GCM(k, n, e)`, with the key `k = HKDF-SHA256(MK, s)` | The encrypted email. We never save `k`: with `MK` and `s` we can make it again |
| `h` | `Argon2id(p + π, sp)`, 19 MiB, 2 iterations, parallelism 1 | The hash of the password. It contains its random salt `sp` and the settings, so we can change the settings later |

At login, the backend finds the user with `kh`, makes the hash again and compares it with `h`. When the email does not exist, it makes a hash anyway and gives the same answer, so nobody can tell if an email is registered.

The email is personal data, so we decrypt it only when we really need it:

1. to show it to its owner, on their account page;
2. to write to the user;
3. to change the key `K`, because every `kh` must then be made again from the email.

Everything else works without the email. The login reads only the user ID, the password hash and the roles, and the pages show only that somebody is logged in.

## Alternatives considered

Passwords:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Argon2id with a pepper** | **Recommended by OWASP; needs a lot of memory for every try, which makes guessing slow** | **One more library (Bouncy Castle); one more secret to keep safe** |
| bcrypt | Default of Spring Security, no extra library | OWASP recommends it only for old systems; uses at most 72 bytes of the password |

Emails:

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Encrypted, with a separate value to find the user** | **The database alone does not show any email** | **More code; two more secrets to keep safe** |
| Plain text | Simplest; we can search and sort by email | Everybody with a copy of the database can read all emails |
| Encrypted, found by a normal hash (SHA-256) | One secret less | Without a key, anybody can compute the hash of a guessed email and check if it is in the database |

## Consequences

- The three secrets must never be lost: without them nobody can log in, and the emails cannot be read any more. The server owner keeps a safe copy of them.
- Once there are real users, we cannot simply replace a secret, because the values in the table `users` were made with the old one. With a new `K` or `MK`, we must make them again from the emails. With a new pepper, the users must set new passwords.
- We can only find a user by the complete email. Searching for a part of an email, or sorting users by email in the database, is not possible.
- For local development and for the tests, the secrets are fixed values in the repository. They protect nothing, so real data must never be saved with them.
- Other modules save the ID of a user, never the email.
- Each hash needs 19 MiB of memory. So the backend makes at most two at the same time, and up to 50 other logins wait. More logins are refused at once, and the page says to try again in a moment.
- The backend also counts the wrong passwords in a row, so that nobody can try passwords forever. It counts for each `kh`, also when the email is not registered, so the email is not readable there either.