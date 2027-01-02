<div align="center">

# 🍽️ Order Up

**Restaurant ordering and kitchen management, from menu to collection**

Group project for *Advanced Software Engineering*

![Status](https://img.shields.io/badge/status-in%20development-yellow)
![Milestone 1](https://img.shields.io/badge/milestone%201-17.12.2026-blue)

</div>

---

## 📖 Overview

Order Up coordinates takeaway orders for a single restaurant, from menu selection through preparation to collection, during a realistic lunch or evening rush with limited portions and collection capacity.
It has a web app for customers and staff and an Android app for customers on the go and kitchen staff, both with an LLM-based conversational menu assistant.

## 🧭 To navigate the project

| To understand… | Read |
| --- | --- |
| What Order Up must do | [Requirements](docs/requirements.md) (original text: [assignment](docs/assignment/order-up.md)) |
| The course's technical requirements | [Shared requirements](docs/assignment/00_shared_requirements.pdf) |
| Which tools we use, and the alternatives | [Technical stack](docs/tech-stack/README.md) |
| How the system is structured | [Architecture](docs/architecture/README.md) (C4 diagrams) |
| How the backend is split into modules | [Components](docs/architecture/components.md) |
| Why we made each decision | [Decision records](docs/decisions/README.md) |
| How we name things and work together | [Contributing guide](CONTRIBUTING.md) |
| What we are working on, and when | [Project board](https://github.com/Verryx-02/Order-Up/projects) (GitHub Projects) |

## 📁 Repository structure

```
.
├── .github/              Issue and pull request templates, code owners, automatic checks, branch ruleset
├── README.md             How to navigate the project
├── CONTRIBUTING.md       Naming conventions and workflow
├── deploy/               Docker Compose files, for our computers and for production
├── docs/
│   ├── assignment/       Original course documents
│   ├── requirements.md   Structured requirements and open questions
│   ├── tech-stack/       Technical stack: categories, options and choices
│   ├── architecture/     C4 diagrams (context, containers, components, code)
│   ├── decisions/        Decision records: architecture (adr/) and tools (tdr/)
│   └── miscellaneous/    Other pages, such as the interfaces between the modules
├── backend/              Spring Boot backend, a modular monolith
└── web-app/              Web app: Spring Boot with Thymeleaf and htmx
```

## 🚀 Start the services

You need [Docker](https://docs.docker.com/get-started/get-docker/).

```bash
cd deploy
cp .env.example .env            # only the first time
docker compose up -d --wait     # starts all the services
```

| Service | Address | Login |
| --- | --- | --- |
| PostgreSQL | `localhost:5432`, database `orderup` | user `orderup`, password in `.env` |
| Garage (photo storage) | `http://localhost:3900`, bucket `photos`, region `garage` | keys in `.env` |
| Mailpit (test mailbox) | inbox at <http://localhost:8025>, SMTP at `localhost:1025` | none |
| Caddy (proxy) | <http://localhost:8000> | none |

Caddy only shows a fixed message here, because on our computers the web app and the backend run outside Docker.

From the same folder, `docker compose down` stops everything and keeps the data.

> [!WARNING]
> `docker compose down -v` also **deletes the data**.

To run Order Up on the production PC, follow the [deployment guide](deploy/README.md).

## ☕ Start the backend

You need Java 25, and the [services](#-start-the-services) running. From the project folder:

```bash
cd backend
./mvnw spring-boot:run          # on Windows: .\mvnw.cmd spring-boot:run
```

The backend is ready at `http://localhost:8080` when the log shows `Started BackendApplication`. It creates the database tables by itself, and loads a sample menu. Stop it with `Ctrl+C`.

It connects to the PostgreSQL started above, with the password in `deploy/.env`. To use another database, set these environment variables:

| Variable | Default |
| --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/orderup` |
| `SPRING_DATASOURCE_USERNAME` | `orderup` |
| `SPRING_DATASOURCE_PASSWORD` | `POSTGRES_PASSWORD` in `deploy/.env` |

If the backend stops with `password authentication failed`, check that `deploy/.env` exists. If you changed the password after the first start, put the old one back: PostgreSQL reads it only when it creates the database.

The tests do not need the services: `./mvnw verify` starts its own temporary PostgreSQL. Only Docker must be running.

## 🌐 Start the web app

You need Java 25, and the [backend](#-start-the-backend) running. Leave it running and open a second terminal in the project folder.

```bash
cd web-app
./mvnw spring-boot:run          # on Windows: .\mvnw.cmd spring-boot:run
```

The web app is ready at <http://localhost:8081> when the log shows `Started WebAppApplication`. Stop it with `Ctrl+C`.

If the login page shows "Order Up is not available right now", check that the backend is running.

## 🔑 Log in with a test user

Started with `./mvnw spring-boot:run`, the backend creates one user for each role. The password is always `order-up`.

| Role | Email |
| --- | --- |
| Customer | `customer@orderup.test` |
| Manager | `manager@orderup.test` |
| Kitchen | `kitchen@orderup.test` |
| Collection | `collection@orderup.test` |

The login page is at <http://localhost:8081/login>. These users exist only on our own computers, never in production.

## 👨‍💻 Team

| GitHub Profiles |
| --- |
| [Francesco Verrengia](https://github.com/Verryx-02) |
| [Riccardo Gottardi](https://github.com/Riccardo-Gottardi) |
| [Polyxeni Sgouroglou](https://github.com/polyxeni-sgouroglou) |

## 🤝 Use of AI

_To be completed_
