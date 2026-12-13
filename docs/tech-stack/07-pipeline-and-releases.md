# Pipeline and releases

[Back to the index](README.md). "Required by" codes are explained there.

| **#** | **Category** | **What it means for Order Up** | **Required by** | **Tool** |
| --- | --- | --- | --- | --- |
| **45** | CI/CD platform | The service that runs the pipeline on every pull request and after every merge. | S, L | GitHub Actions |
| **46** | Docker image build | How the pipeline turns the backend and web app into versioned Docker images. | S | Dockerfile |
| **47** | Image registry | Where built images are stored, so the server runs exactly the tested image. | L | GitHub Container Registry |
| **48** | Versioning and release notes | How releases are numbered and described, so images, the app package and features link to a release. | S, L | release-please (GitHub Action) |
| **49** | Dependency updates | Automatic warnings or pull requests for outdated or vulnerable libraries. | L, P | Dependabot |
| **50** | Secret scanning | Checks every push for passwords or keys committed by mistake. | L | GitHub secret scanning with push protection |
| **51** | Secrets management | Where database passwords, the LLM key and the app signing key live for the pipeline and the server. | L | GitHub secrets + Compose secrets |

## 45. CI/CD platform

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **GitHub Actions** | **Built into GitHub; free runners (unlimited for public repositories, a monthly allowance for private ones); large marketplace of ready-made actions** | **Vendor-specific YAML syntax** |
| Jenkins | Very flexible | A server you install and maintain yourselves |
| CircleCI and similar services | Fast hosted runners | Separate account; no advantage for a repository already on GitHub |

**Decision: GitHub Actions.**

## 46. Docker image build

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Dockerfile (multi-stage)** | **Every step visible; standard; same approach for the web app image** | **You write and maintain it** |
| Spring Boot buildpacks (`spring-boot:build-image`) | No Dockerfile; sensible defaults | Less control; needs a Docker daemon; slow first build |
| Jib | No Docker daemon needed; fast layered builds | Java only, so the web app image needs another method |

**Decision: multi-stage Dockerfiles**, one per deployed service (backend and web app).

## 47. Image registry

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **GitHub Container Registry** | **Same login as the repository; images linked to the repository** | **Private images count against your plan's storage** |
| Docker Hub | The best-known registry | Pull limits on the free plan; separate account |
| No registry: build on the server | Simplest | Breaks "build once": the image running in production is not the one that was tested |

**Decision: GitHub Container Registry.** The pipeline pushes with the workflow's own token, so each image package must be linked to the repository from its first push.

## 48. Versioning and release notes

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **release-please (GitHub Action)** | **Reads Conventional Commits (already used in the repository), opens a release pull request with the next version and changelog** | **Commit messages must stay consistent** |
| semantic-release | Fully automatic releases | Node.js tool; less control over each release |
| Manual Git tags + GitHub's generated release notes | Simplest | Version numbers chosen by hand |

**Decision: release-please**, with a manifest configuration so that the backend, the web app and the mobile app are released as separate components of the same repository.

## 49. Dependency updates

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Dependabot** | **Built into GitHub; free for private repositories too** | **One pull request per dependency unless grouped** |
| Renovate | Very configurable; groups updates | Extra app and configuration to learn |

**Decision: Dependabot** for Maven, Gradle, npm (if the web app uses it), Docker and GitHub Actions.

## 50. Secret scanning

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **GitHub secret scanning with push protection** | **Blocks pushes that contain known key formats** | **Free only for public repositories** |
| Gitleaks (pipeline step or pre-commit hook) | Free for private repositories too; can run on your laptop before committing | Catches a secret only after it is committed, unless the hook is used |
| TruffleHog | Checks whether a found key is still valid | Heavier to run |

**Decision: GitHub secret scanning with push protection.** Push protection for the repository is off by default and must be enabled in the repository settings.

## 51. Secrets management

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **GitHub Actions secrets for the pipeline + Compose secrets from files on the server, never committed** | No external service at run time; no extra accounts; secrets live in two places only, both under the team's control | Changing a secret is manual; the files on the server are plain text while it runs; no audit log |
| GitHub environment secrets (separate per environment) | Different secrets for test and production | Needs a deployment job in GitHub, which the pull-based deployment does not have |
| External secret manager (Infisical, Bitwarden Secrets Manager, Doppler) | One shared copy; secrets fetched at start, so none stays on disk; OpenID Connect login from GitHub Actions on some plans | Containers cannot start when the service is unreachable; the server still keeps a credential that reads every production secret; free plans lack an audit log (Infisical) or allow two users (Bitwarden Secrets Manager); new accounts to protect |
| Self-hosted secret manager (OpenBao, the open-source fork of Vault) | Audit log; short-lived database credentials | Ours to run, unseal and back up, on the same machine it protects |


**Decision: no external secret manager.** Production secrets never reach GitHub, because the server pulls each release itself. See [ADR 7001](../adr/tools/7001-secrets-without-external-manager.md).

- On the server: Compose secrets read from files in a folder outside the repository, readable only by the account of the server's owner. Containers see them under `/run/secrets/`; Spring Boot reads them with `spring.config.import=configtree:/run/secrets/` and PostgreSQL with `POSTGRES_PASSWORD_FILE`. They are never passed as environment variables.
- In the pipeline: GitHub Actions repository secrets, limited to what the jobs need, such as the SonarQube Cloud token and the Android signing key. GitHub does not pass them to workflows triggered by pull requests from forks.
- For local development: a committed `.env.example` with fake values; the real files are listed in `.gitignore`.
- A backup copy of every production secret, above all the Android signing key, is kept in a password manager.
