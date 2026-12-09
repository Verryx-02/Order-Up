# Pipeline and releases

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**                 | **What it means for Order Up**                                                                      | **Required by** | **Tool**                                    |
| ------ | ---------------------------- | --------------------------------------------------------------------------------------------------- | --------------- | ------------------------------------------- |
| **45** | CI/CD platform               | The service that runs the pipeline on every pull request and after every merge.                     | S, L            | GitHub Actions                              |
| **46** | Docker image build           | How the pipeline turns the backend and web app into versioned Docker images.                        | S               | Dockerfile                                  |
| **47** | Image registry               | Where built images are stored, so the server runs exactly the tested image.                         | L               | GitHub Container Registry                   |
| **48** | Versioning and release notes | How releases are numbered and described, so images, the app package and features link to a release. | S, L            | release-please (GitHub Action)              |
| **49** | Dependency updates           | Automatic warnings or pull requests for outdated or vulnerable libraries.                           | L, P            | Dependabot                                  |
| **50** | Secret scanning              | Checks every push for passwords or keys committed by mistake.                                       | L               | GitHub secret scanning with push protection |
| **51** | Secrets management           | Where database passwords, the LLM key and the app signing key live for the pipeline and the server. | L               |                                             |

## 45. CI/CD platform

| Option                        | Advantages                                                                                                                | Disadvantages                                                     |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- |
| GitHub Actions                | Built into GitHub; course default; free runners (unlimited for public repositories, a monthly allowance for private ones) | Vendor-specific YAML syntax                                       |
| Jenkins                       | Very flexible                                                                                                             | A server you install and maintain yourselves                      |
| CircleCI and similar services | Fast hosted runners                                                                                                       | Separate account; no advantage for a repository already on GitHub |

## 46. Docker image build

| Option                                             | Advantages                                                        | Disadvantages                                         |
| -------------------------------------------------- | ----------------------------------------------------------------- | ----------------------------------------------------- |
| Dockerfile (multi-stage)                           | Every step visible; standard; same approach for the web app image | You write and maintain it                             |
| Spring Boot buildpacks (`spring-boot:build-image`) | No Dockerfile; sensible defaults                                  | Less control; needs a Docker daemon; slow first build |
| Jib                                                | No Docker daemon needed; fast layered builds                      | Java only, so the web app image needs another method  |

## 47. Image registry

| Option                           | Advantages                                                    | Disadvantages                                                                       |
| -------------------------------- | ------------------------------------------------------------- | ----------------------------------------------------------------------------------- |
| GitHub Container Registry        | Same login as the repository; images linked to the repository | Private images count against your plan's storage                                    |
| Docker Hub                       | The best-known registry                                       | Pull limits on the free plan; separate account                                      |
| No registry: build on the server | Simplest                                                      | Breaks "build once": the image running in production is not the one that was tested |

## 48. Versioning and release notes

| Option                                             | Advantages                                                                                                                    | Disadvantages                                |
| -------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------- |
| release-please (GitHub Action)                     | Reads Conventional Commits (already used in the repository), opens a release pull request with the next version and changelog | Commit messages must stay consistent         |
| semantic-release                                   | Fully automatic releases                                                                                                      | Node.js tool; less control over each release |
| Manual Git tags + GitHub's generated release notes | Simplest                                                                                                                      | Version numbers chosen by hand               |

## 49. Dependency updates

| Option     | Advantages                                           | Disadvantages                                  |
| ---------- | ---------------------------------------------------- | ---------------------------------------------- |
| Dependabot | Built into GitHub; free for private repositories too | One pull request per dependency unless grouped |
| Renovate   | Very configurable; groups updates                    | Extra app and configuration to learn           |

## 50. Secret scanning

| Option                                      | Advantages                                                                  | Disadvantages                                                        |
| ------------------------------------------- | --------------------------------------------------------------------------- | -------------------------------------------------------------------- |
| GitHub secret scanning with push protection | Blocks pushes that contain known key formats                                | Free only for public repositories                                    |
| Gitleaks (pipeline step or pre-commit hook) | Free for private repositories too; can run on your laptop before committing | Catches a secret only after it is committed, unless the hook is used |
| TruffleHog                                  | Checks whether a found key is still valid                                   | Heavier to run                                                       |

## 51. Secrets management

| Option                                                                | Advantages                                | Disadvantages                                                    |
| --------------------------------------------------------------------- | ----------------------------------------- | ---------------------------------------------------------------- |
| GitHub Actions secrets + a `.env` file on the server, never committed | Simple and free                           | Changing a password is manual; the server file must be protected |
| GitHub environment secrets (separate per environment)                 | Different secrets for test and production | Private repositories need GitHub Pro                             |
| External secret manager (Doppler, Infisical, Vault)                   | Central place, audit log, rotation        | One more service and account; more than the course needs         |
