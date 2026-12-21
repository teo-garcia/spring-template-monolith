# Spring Boot monolith

Started from
[`spring-template-monolith`](https://github.com/teo-garcia/spring-template-monolith).
Setup, commands, and settings are in the README.

The tasks module is the worked example: the `modules/tasks` package
(controller, service, repository, DTO records) and its tests. Copy its shape for a new
module, and delete it once the project has its own.

## Done means

- `make check` passes.
- The unit tests use H2, not PostgreSQL. Run the application against PostgreSQL
  before trusting a new query or migration.

## API contract

Clients, and the types generated from `/openapi.json`, depend on these:

- Success and error envelopes. A `422` has `error: "ValidationError"` and
  `errors`, a map from each field to an array of messages.
- camelCase fields, string ids, unknown fields rejected, errors without SQL or
  stack traces.
- Every new endpoint is documented exactly: required and nullable fields, enums,
  and the error responses it can return.

CI runs the shared suite against the production build, including PostgreSQL and
Redis outages. It exercises `/api/v1/tasks`, so remove the "Shared backend
conformance" step when you delete the tasks module.

## Data

- Flyway runs `src/main/resources/db/migration`. Applied migrations are
  permanent: add the next `V<n>__<name>.sql`. Migrations run as their own step
  (`make db-deploy`), never at application startup.

## Gotchas

- `make format` applies google-java-format; run it before `make check`.
- Build with a Java 25 JDK, 25.0.4 or newer. The build rejects anything else.
- Redis is optional at runtime. Code that uses it must keep the request working
  when it is down.
- springdoc marks response fields optional unless told otherwise. Give each one
  `@Schema(requiredMode = RequiredMode.REQUIRED)`, plus `nullable = true` where
  it can be null, or generated clients get the wrong types.
