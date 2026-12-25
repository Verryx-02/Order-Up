# Security

## Report a problem

Please do not open a public issue. 
Use [Report a vulnerability](https://github.com/Verryx-02/Order-Up/security/advisories/new), which keeps your message private.

## Active protections

| Protection | What it does | Where it is set |
| --- | --- | --- |
| Secret scanning | Looks for passwords and keys in the repository | GitHub settings |
| Push protection | Blocks a push that contains a known type of key | GitHub settings |
| Dependabot alerts | Warn us when a library we use has a known security problem | GitHub settings |
| Dependabot security updates | Open a pull request with the fixed version | GitHub settings |
| Dependabot version updates | Propose new versions once a month | [dependabot.yml](dependabot.yml) |
| CodeQL | Looks for security problems in the code and in the workflows | [codeql.yml](workflows/codeql.yml) |
| SonarQube | Checks the quality and the security of new code | [checks.yml](workflows/checks.yml) |
| Rules on `main` | Every change needs a pull request approved by another person, and all the checks must pass | [rulesets](rulesets/README.md) |

## Passwords and keys

They are never in the repository. [TDR 0011](../docs/decisions/tdr/0011-secrets-without-external-manager.md) explains where we keep them.
