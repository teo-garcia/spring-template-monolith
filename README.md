<div align="center">

# Spring Template Monolith

**Production-ready Spring Boot monolith with JPA/Flyway, Redis, health checks, and metrics**

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25_LTS-007396?logo=openjdk&logoColor=white)](https://openjdk.org)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white)](https://spring.io)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white)](https://postgresql.org)

Part of the [@teo-garcia/stack](https://github.com/teo-garcia/stack) ecosystem

</div>

---

## Features

| Category          | Technologies                                                      |
| ----------------- | ----------------------------------------------------------------- |
| **Framework**     | Spring Boot 4.1, Spring MVC, Bean Validation                      |
| **Database**      | PostgreSQL 18, Spring Data JPA (Hibernate), Flyway                |
| **Redis**         | Lettuce, RedisTemplate, and readiness checks                     |
| **Observability** | Actuator health, Prometheus, Micrometer Tracing (OTel), Logstash  |
| **Type Safety**   | Java 25 LTS, records, Bean Validation, compiler release checks    |
| **Testing**       | JUnit 5, MockMvc, H2, JaCoCo                                     |
| **Code Quality**  | Spotless (google-java-format), Checkstyle, structured logging     |
| **DevOps**        | Docker (multi-stage), Compose, GitHub Actions CI/CD               |

---

## Requirements

- Java 25.0.4 or newer in the Java 25 LTS line (Temurin recommended)
- `./mvnw` (Maven 3.9.16 is downloaded by the wrapper)
- Docker and Docker Compose
- PostgreSQL 18 + Redis (via Compose)

---

## Quick Start

```bash
cp .env.example .env
cp .env.test.example .env.test
docker compose up -d db redis
make db-deploy
make dev
```

The app starts on `http://localhost:3000`. `make dev` and development Compose
enable Swagger UI at `/docs` and the schema at `/openapi.json` by default.
Open **Tasks**, expand **POST /api/v1/tasks**, and select **Try it out** to submit
the example. To see the validation response, change the title to spaces and submit again.
Swagger sends requests to the current origin by default. Set `OPENAPI_SERVER_URL`
to override the API base URL.

Use `PORT` for direct runs and development Compose. With
`docker-compose.prod.yml` layered over `docker-compose.yml`, nginx publishes
`HTTP_PORT` (default 8080) and forwards to `app:3000` regardless of `PORT`.
Use a production environment file for deployment. The UI and schema default to
disabled in production. Set `DOCS_ENABLED=true` there only when you intend to
expose both routes.

---

## Scripts

| Command              | Description                              |
| -------------------- | ---------------------------------------- |
| `make dev`           | Load `.env` and start Spring Boot with concise Maven output |
| `make build`         | Create production jar                    |
| `make check`         | Run Checkstyle + format check + tests + JaCoCo |
| `make start`         | Run production jar (`java -jar target/*.jar`) |
| `make test`          | Run unit tests                           |
| `make coverage`      | Run tests with JaCoCo (`target/site/jacoco`) |
| `make lint-check`    | Checkstyle + Spotless check              |
| `make format`        | Spotless apply (google-java-format)      |
| `make format-check`  | Spotless check                           |
| `make db-migrate`    | Apply pending Flyway migrations locally |
| `make db-deploy`     | Apply migrations (production)            |
| `make db-seed`       | Seed deterministic sample data (`--app.seed=true`) |
| `make docker-dev`    | Start the full development stack        |

Maven equivalents: `./mvnw spring-boot:run`, `./mvnw verify -Pcoverage`,
`./mvnw checkstyle:check spotless:check`.

---

## API

- `GET /health`, `GET /health/live`, `GET /health/ready` — health (Actuator-backed)
- `GET /metrics` — Prometheus text
- `GET /docs`, `GET /openapi.json` — OpenAPI/Swagger UI (springdoc)
- `GET /api/v1/tasks?page=1&pageSize=20&status=PENDING&priority=1` — paginated list
- `POST /api/v1/tasks` — create
- `GET /api/v1/tasks/{id}` — get one
- `PATCH /api/v1/tasks/{id}` — update
- `DELETE /api/v1/tasks/{id}` — soft delete

Success envelope: `{success, statusCode, timestamp, path, method, data, meta{requestId, version}}`
Error envelope: `{success:false, statusCode, timestamp, path, method, message, error, errors, meta{requestId}}`
Paginated: `{data, meta:{total, page, pageSize}}`

Every `422` has `error: "ValidationError"` and `errors`, a map from each JSON field
(or query parameter, or `body`) to a list of messages. Task ids are strings.

Invalid input is `422` (bad body fields, wrong JSON types, unknown fields, null
characters, `page` below 1, `pageSize` outside 1-100, bad `status`); broken JSON is
`400`; wrong content type is `415`; wrong method is `405`; unknown or malformed ids
are `404`. Responses never contain SQL, driver, or stack-trace text; unexpected
errors return a generic `500` and the detail stays in the logs. `PATCH` leaves
omitted fields unchanged; `"description": null` clears it, and `null` for any other
field is `422`.

Rate limiting keys on the socket address and ignores `X-Forwarded-For` unless
`TRUST_PROXY_HOPS` is set. `1` (as in `docker-compose.prod.yml`) uses the entry the
bundled nginx appended; `N` uses the Nth entry from the right. Limited responses are
`429` with `X-RateLimit-*` and `Retry-After`. An incoming `X-Request-ID` is kept only
when it matches `[A-Za-z0-9._-]{1,128}`.

Outages: with Redis down the API keeps working and `/health/ready` returns `503`.
With the database down `/health/ready` returns `503` and requests return `503`
within about 3 seconds (`connection-timeout`); both recover without a restart.

---

## Migration Safety

Run Flyway migrations as a pre-deploy step with `make db-deploy` before the new version starts. Do not run migrations from app startup, request handlers, seed, or tests against a shared DB.

Production migrations must be backward-compatible. Expand-contract: add nullable columns/tables/indexes before code uses them; backfill explicitly; deploy code that stops reading old shape; then remove/narrow schema in a later release.

`make db-deploy` is idempotent. Rollback is backup restore + compatible code, or forward-fix migration. `make db-reset` (`flyway:clean`) is local/test-only.

The production image also contains a finite migration entry point for schedulers
such as an ECS one-off task:

```bash
java -Dloader.main=com.teogarcia.springmonolith.MigrationApplication \
  -cp app.jar org.springframework.boot.loader.launch.PropertiesLauncher
```

Run that command from the same immutable image digest before rolling out the new
service revision.

---

## Environment

Copy `.env.example` to `.env`. `make dev`, `make start`, and database commands
load `.env` automatically. Application settings are validated at boot through
`@ConfigurationProperties`; datasource settings fail fast when the connection
pool starts. `DATABASE_URL` is the canonical database address.

### Container Releases

Pushing a `vX.Y.Z` tag verifies the production image, then publishes semver tags
to `ghcr.io/<owner>/<repository>` with an SBOM and provenance attestation. Run
`make db-deploy` as a separate pre-deploy step. Roll back application code by
deploying a prior immutable image digest; keep database changes compatible with
both versions.

---

## Observability

- Plain local logs and JSON production logs via `logstash-logback-encoder`; request
  events carry normalized route, status, duration, request ID, and active trace/span
  IDs. `LOG_LEVEL` controls application verbosity without enabling debug logs for the
  whole framework
- `X-Request-ID` header round-trips; error `meta.requestId` mirrors it
- Micrometer Prometheus at `/metrics`, histogram buckets for p95/p99 (via `MetricsInterceptor`)
- OTel traces via Spring Boot's OpenTelemetry starter
  (`OTEL_EXPORTER_OTLP_TRACES_ENDPOINT`)
- Tracing is off in the base development stack; the observability Compose override
  enables it when a collector is present

---

## After creating from this template

1. Rename the `com.teogarcia.springmonolith` package in source, tests and
   logging configuration. Update the migration command above to match.
   Rename the `spring-template-monolith` artifact in `pom.xml`.
2. Set `APP_NAME` and a nonempty `OTEL_SERVICE_NAME` in `.env.example` and
   your local `.env` if you already copied it. Choose a fresh database and
   set both `DATABASE_NAME` (Compose) and the database name at the end of
   `DATABASE_URL` (local Spring and Flyway) to match.
3. Trim `Tasks` sample domain or replace with your bounded context.
4. Review `V1__create_tasks.sql`, add versioned SQL migrations, and apply them with
   `make db-migrate`.
5. Pass secrets through environment variables at runtime. Keep them out of the image.
