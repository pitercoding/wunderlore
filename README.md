# Wunderlore

![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Next.js](https://img.shields.io/badge/Next.js-16.5.1-000000?logo=nextdotjs&logoColor=white)
![React](https://img.shields.io/badge/React-19.3.1-61DAFB?logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-6-3178C6?logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.1-6BA539?logo=openapiinitiative&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
[![Backend CI](https://github.com/pitercoding/wunderlore/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/pitercoding/wunderlore/actions/workflows/backend-ci.yml)
[![Frontend CI](https://github.com/pitercoding/wunderlore/actions/workflows/frontend-ci.yml/badge.svg)](https://github.com/pitercoding/wunderlore/actions/workflows/frontend-ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Wunderlore** is a web app about Tolkien's world. You can browse quotes from the Middle-earth films and play five small games about its characters, places and history. Scores can be published to a leaderboard.

> **Wunderlore is a personal portfolio project and a fan project.** It shows a Java/Spring Boot REST API working together with a Next.js frontend. It is not a commercial product.
>
> Wunderlore is an unofficial fan project. It is not affiliated with, endorsed or sponsored by the Tolkien Estate or the rights holders of the film adaptations.

| | Link |
| --- | --- |
| **Live app** | [wunderlore.vercel.app](https://wunderlore.vercel.app/) |
| **API documentation (Swagger UI)** | [wunderlore-api.onrender.com/swagger-ui/index.html](https://wunderlore-api.onrender.com/swagger-ui/index.html) |
| **Repository** | [github.com/pitercoding/wunderlore](https://github.com/pitercoding/wunderlore) |

The frontend is hosted on Vercel and the backend on Render. The leaderboard database is PostgreSQL on Neon. The backend and the database both run on free plans, so they can go to sleep when idle. The first request after a quiet period may be slow while they start again.

## Screenshots

| | |
| --- | --- |
| ![Home page with the title, the main navigation and the cards for the games and the quotes](docs/screenshots/home.jpg) | ![Leaderboard overview with the top three results of each Lore Challenge difficulty](docs/screenshots/leaderboard.jpg) |
| **Home page** | **Leaderboard** |
| ![A Where in Middle-earth round asking where Cirith Ungol is, with the map below](docs/screenshots/game.jpg) | ![Swagger UI showing the Wunderlore API description and the Lore Challenge endpoints](docs/screenshots/swagger-ui.jpg) |
| **Where in Middle-earth** | **API documentation** |

The leaderboard on the live app holds fictional demo entries.

## Table of contents

- [Wunderlore](#wunderlore)
  - [Screenshots](#screenshots)
  - [Table of contents](#table-of-contents)
  - [Features](#features)
  - [Games](#games)
  - [Tech stack](#tech-stack)
  - [Architecture](#architecture)
  - [API documentation](#api-documentation)
  - [Project structure](#project-structure)
  - [Running locally](#running-locally)
    - [Prerequisites](#prerequisites)
    - [1. Get the code](#1-get-the-code)
    - [2. Configure the environment](#2-configure-the-environment)
    - [3. Start the backend](#3-start-the-backend)
    - [4. Start the frontend](#4-start-the-frontend)
    - [Optional: enable the leaderboard](#optional-enable-the-leaderboard)
    - [Ports](#ports)
  - [Environment variables](#environment-variables)
  - [Testing](#testing)
  - [Continuous integration](#continuous-integration)
  - [Known limitations](#known-limitations)
  - [Image credits](#image-credits)
  - [Fan project notice](#fan-project-notice)
  - [License](#license)
  - [Author](#author)

## Features

- **Five games** about Tolkien's world, each with its own page and scene.
- **Quotes**: browse memorable lines from the films, page by page, with the character who said each one.
- **Leaderboard**: publish a finished game with a nickname. Each game and difficulty level is ranked separately.
- **Difficulty levels**: easy, medium and hard in three of the games.
- **Fair play**: the backend keeps the correct answers and sends them only after you answer.
- **Documented API**: every endpoint is described in an OpenAPI document with Swagger UI.
- **Accessibility**: keyboard navigation (including the map), a skip link, visible focus and reduced-motion support.
- **Friendly errors**: loading states, an error page with a retry button, and a hint when the backend is waking up.

## Games

| Game | How it works |
| --- | --- |
| **Lore Challenge** | A 10-question trivia game. Pick a category (characters, places, peoples, history, events, or all) and a difficulty. Questions come from a curated bank of 300. |
| **Who Am I?** | 10 rounds. Guess a character from up to five clues. The fewer clues you need, the more points you get (100 down to 20). |
| **Where in Middle-earth** | 10 places on an original map. Click where you think each place is. The closer you are, the more you score. |
| **Which Character Are You?** | A 10-question personality quiz. Your answers point to one of ten Tolkien characters. This game has no score, so it is not on the leaderboard. |
| **Who Said It?** | Read a line of dialogue and choose which character said it. You can play single rounds or a 10-question match. |

Lore Challenge, Who Am I? and Where in Middle-earth use curated data stored in the backend. Quotes and Who Said It? use [The One API](https://the-one-api.dev/documentation) and need an access token (see [Environment variables](#environment-variables)).

## Tech stack

| Area | Technology |
| --- | --- |
| **Frontend** | Next.js 16.5.1 (App Router), React 19.3.1, TypeScript 6, CSS Modules |
| **Backend** | Java 21, Spring Boot 4.2.0, Spring Web MVC, Maven (with the Maven Wrapper) |
| **API documentation** | SpringDoc OpenAPI 3.2.1 and Swagger UI |
| **Data** | PostgreSQL 18, Spring Data JPA, Flyway migrations (used only by the leaderboard) |
| **External data** | The One API, called by the backend |
| **Testing** | JUnit, Spring Boot test support and Testcontainers (backend), Vitest and Testing Library (frontend) |
| **Linting** | ESLint with `eslint-config-next` |
| **Infrastructure** | Docker and Docker Compose, GitHub Actions, Dependabot, Vercel (frontend), Render (backend), Neon (production PostgreSQL) |

## Architecture

```text
Browser ──> Next.js frontend (Vercel) ──> Spring Boot API (Render) ──> The One API
                                                  │
                                                  └──> PostgreSQL (leaderboard only)
                                                       local: Docker · production: Neon
```

- The frontend calls the backend from the Next.js server. The backend URL is read from `API_URL` and is never sent to the browser.
- The backend holds the game rules and the correct answers. Game state lives in memory and is never saved. Only a published result is stored.
- PostgreSQL is optional. It is turned on with `WUNDERLORE_PERSISTENCE_ENABLED=true`. While it is off, every game still works and the leaderboard answers `503`.
- Game creation and leaderboard publishing have simple in-memory rate limits.
- Errors are returned as `application/problem+json` (RFC 9457).
- The backend and frontend tests share JSON files in [`contracts/`](contracts), so both sides are checked against the same API shape.

## API documentation

The backend describes its own API with OpenAPI 3.1, generated from the controllers by SpringDoc.

| What | Where (live) | Where (local) |
| --- | --- | --- |
| Swagger UI | [`/swagger-ui/index.html`](https://wunderlore-api.onrender.com/swagger-ui/index.html) | `http://localhost:8080/swagger-ui/index.html` |
| OpenAPI document (JSON) | [`/v3/api-docs`](https://wunderlore-api.onrender.com/v3/api-docs) | `http://localhost:8080/v3/api-docs` |

Every endpoint has a summary, a tag, its parameters, the success response and the error responses it can return. A test fails if an endpoint is added without them, so the documentation stays in step with the API. Swagger UI lets you try the endpoints, but a request to the live API creates a real game in memory and is rate limited.

## Project structure

```text
wunderlore/
├── .github/
│   ├── workflows/           # Backend CI and Frontend CI
│   ├── dependabot.yml       # Weekly dependency updates
│   └── PULL_REQUEST_TEMPLATE.md
├── backend/                 # Spring Boot API
│   ├── src/main/java/com/wunderlore/
│   │   ├── client/theone/   # The One API client
│   │   ├── controller/      # Quotes, books and health endpoints
│   │   ├── game/            # The five games
│   │   ├── lore/            # Lore data loading
│   │   ├── openapi/         # API documentation settings and error annotations
│   │   ├── persistence/     # Switch for the database layer
│   │   └── ranking/         # Leaderboard
│   ├── src/main/resources/  # Configuration, curated data, Flyway migrations
│   └── Dockerfile
├── contracts/               # Shared JSON fixtures for API tests
├── docs/screenshots/        # Images used in this README
├── frontend/                # Next.js app
│   ├── public/images/       # Scene images and credits
│   └── src/
│       ├── app/             # Pages (home, games, quotes, leaderboard)
│       ├── components/      # Shared UI components
│       └── lib/             # API client functions, ranking and SEO helpers
├── compose.yaml             # Local PostgreSQL (and the backend container)
├── .env.example             # Backend and Docker Compose settings
└── LICENSE
```

## Running locally

### Prerequisites

- **Java 21**
- **Node.js 22** and npm
- **Docker with Docker Compose**, only if you want the leaderboard (it provides PostgreSQL)

You do not need to install Maven. The project includes the Maven Wrapper.

### 1. Get the code

```bash
git clone https://github.com/pitercoding/wunderlore.git
cd wunderlore
```

### 2. Configure the environment

```bash
cp .env.example .env
cp frontend/.env.example frontend/.env.local
```

- The root `.env` is read by the backend and by Docker Compose.
- `frontend/.env.local` is read by the frontend. It sets `API_URL=http://localhost:8080`.
- To use Quotes and Who Said It?, set `THE_ONE_API_ACCESS_TOKEN` in `.env`. You can get a token from [The One API](https://the-one-api.dev/documentation).
- `.env` files are ignored by Git. Never commit real tokens or passwords.

### 3. Start the backend

The backend must start before you use the frontend.

```bash
cd backend
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

The backend listens on port **8080**. To check it, open [localhost:8080/health](http://localhost:8080/health). It should answer:

```json
{"status":"UP"}
```

The API documentation is at [localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

With the default settings the backend starts **without a database**. All five games work. The leaderboard answers `503`.

### 4. Start the frontend

In another terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs on port **3000**. Open [localhost:3000](http://localhost:3000) in your browser.

### Optional: enable the leaderboard

1. In `.env`, set a password of your choice: `DB_PASSWORD=<your-password>`.
2. In `.env`, set `WUNDERLORE_PERSISTENCE_ENABLED=true`.
3. Start PostgreSQL from the repository root:

   ```bash
   docker compose up -d postgres
   ```

   It listens on host port **5433**. The default `DB_URL` in `.env.example` already points to it.
4. Start (or restart) the backend. Flyway creates the leaderboard table when it starts.

If persistence is enabled in `.env` but PostgreSQL is not running, the backend does not start.

### Ports

| Service | Port |
| --- | --- |
| Frontend (`npm run dev`) | 3000 |
| Backend | 8080 |
| PostgreSQL (Docker Compose) | 5433 on the host |

## Environment variables

Backend settings go in the root `.env`. See [`.env.example`](.env.example) for all comments.

| Variable | Required | Purpose |
| --- | --- | --- |
| `WUNDERLORE_PERSISTENCE_ENABLED` | No (default `false`) | Turns on PostgreSQL and the leaderboard |
| `DB_PASSWORD` | When persistence is on, and for Docker Compose | Database password. Use your own value |
| `DB_USERNAME` | For Docker Compose | Database user |
| `DB_NAME` | No | Database name for Docker Compose |
| `DB_PORT` | No (default `5433`) | Host port for the PostgreSQL container |
| `DB_URL` | No | JDBC URL used by the backend when run locally |
| `BACKEND_PORT` | No (default `8080`) | Host port for the backend container |
| `THE_ONE_API_ACCESS_TOKEN` | For Quotes and Who Said It? | Token for The One API |

Frontend settings go in `frontend/.env.local`. See [`frontend/.env.example`](frontend/.env.example).

| Variable | Required | Purpose |
| --- | --- | --- |
| `API_URL` | Yes | Base URL of the backend. It is read only on the server |

## Testing

```bash
# Backend (from backend/)
./mvnw verify

# Frontend (from frontend/)
npm test
npm run lint
npx next typegen && npx tsc --noEmit
npm run build
```

- Backend tests do not need a database or a The One API token, and they ignore your local `.env`, so they give the same result on every machine.
- The tests that use a real PostgreSQL (Testcontainers) need Docker and are skipped when no Docker daemon is available.
- A backend test checks that every endpoint is documented in the OpenAPI document.

## Continuous integration

Two GitHub Actions workflows run on pushes and pull requests to `main`:

- [Backend CI](.github/workflows/backend-ci.yml): sets up Java 21 and runs `./mvnw verify`.
- [Frontend CI](.github/workflows/frontend-ci.yml): sets up Node.js and runs `npm ci`, lint, type check, tests and build.

Other repository settings:

- **Dependabot** opens weekly update pull requests for Maven, npm, GitHub Actions and Docker.
- **The `main` branch is protected**: changes go through a pull request, both CI checks must pass, force pushes and deletion are blocked, and pull requests are merged with squash.
- A [pull request template](.github/PULL_REQUEST_TEMPLATE.md) asks for a summary, the motivation, the implementation and the testing.

## Known limitations

- A game in progress is kept in memory only. It is lost if the backend restarts, and it expires 30 minutes after it starts (10 minutes for a single Who Said It? round). Published leaderboard results are different: they are saved in PostgreSQL and are not lost.
- There are no user accounts. The leaderboard uses nicknames only.
- Quotes and Who Said It? depend on The One API and its token.
- The backend (Render) and the database (Neon) run on free plans. The first request after being idle can be slow.
- The API documentation is public, like the API itself.

## Image credits

The scene background images come from free image platforms. For most of them the author and licence were not recorded. Everything that is known, and what is not, is written in [`frontend/public/images/ATTRIBUTIONS.md`](frontend/public/images/ATTRIBUTIONS.md). The site footer links to it as "Image credits".

## Fan project notice

Wunderlore is an unofficial fan project. It is not affiliated with, endorsed or sponsored by the Tolkien Estate or the rights holders of the film adaptations.

## License

The source code is licensed under the [MIT License](LICENSE).

## Author

**Piter Gomes** — Computer Science Student & Full-Stack Developer

[Email](mailto:piterg.bio@gmail.com) | [LinkedIn](https://www.linkedin.com/in/piter-gomes-4a39281a1/) | [GitHub](https://github.com/pitercoding) | [Portfolio](https://portfolio-pitergomes.vercel.app/)
