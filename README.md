# Heartbeat Monitor

Heartbeat Monitor is a self-hosted monitoring application for scheduled jobs and other recurring processes. A monitored job reports its result by sending an HTTP request to a unique endpoint. The application keeps a ping history and derives the current job status from the latest ping, the expected interval, and a configurable grace period.

The project is built as a server-rendered Spring Boot application and is currently under active development.

## Features

- User registration and form-based authentication
- User-owned jobs with create, read, update, and delete operations
- Unique secret ping token for each job
- Ping token rotation with immediate invalidation of the previous token
- Separate endpoints for successful and failed runs
- Recent ping history on the job detail page
- Configurable interval and grace period
- Pause and resume monitoring without discarding incoming pings
- Flyway-managed PostgreSQL schema

## Job statuses

| Status | Meaning |
| --- | --- |
| `UNKNOWN` | The job has not sent a ping yet. |
| `HEALTHY` | The latest ping was successful and arrived within the expected time. |
| `FAILING` | The latest ping reported a failure and the next ping is not overdue. |
| `MISSED` | No new ping arrived before the interval and grace period expired. |
| `PAUSED` | Monitoring is paused. Incoming pings are still recorded. |

## Technology

- Java 25
- Spring Boot 4.1
- Spring MVC and Thymeleaf
- Spring Security
- Spring Data JPA and Hibernate
- PostgreSQL
- Flyway
- Bootstrap 5
- Maven Wrapper

## Local development

### Requirements

- Java 25
- Docker with Docker Compose

### Start local services

```bash
docker compose up -d
```

The local database runs on `localhost:5432` with the settings defined in `application-local.yaml` and `compose.yaml`. Mailpit receives local development emails over SMTP on `localhost:1025`, and its web interface is available at [http://localhost:8025](http://localhost:8025).

### Start the application

```bash
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

Open [http://localhost:8080/auth/signup](http://localhost:8080/auth/signup) to create an account. Flyway applies pending database migrations automatically when the application starts.

### Run the tests

```bash
./mvnw test
```

Tests use a disposable PostgreSQL instance managed by Testcontainers. Docker must be running, but the local development database does not need to be started and is never modified by the tests.

## Recording pings

Each job receives a secret token. The ping paths are shown on its detail page.

Report a successful run:

```bash
curl -X POST http://localhost:8080/api/pings/<token>
```

Report a failed run:

```bash
curl -X POST http://localhost:8080/api/pings/<token>/failed
```

A valid token returns `204 No Content`. An unknown token returns `404 Not Found`.

The token authorizes the request and must be treated as a secret. The ping endpoints do not require a login so they can be called by cron jobs and external systems. Rotating a token immediately invalidates the previous token, and existing integrations must be updated with the new endpoint.

## Security model

- Web pages require an authenticated session, except for login and signup.
- Jobs are queried and modified using both the job ID and authenticated user ID.
- Passwords are hashed with BCrypt.
- Ping tokens can be rotated if they are exposed or otherwise compromised.
- CSRF protection is enabled for web requests.
- CSRF protection is disabled only for the token-authenticated ping endpoints.

## Project structure

The application currently uses a package-by-layer structure:

```text
controllers/    HTTP and web controllers
dtos/           Form and response data
enums/          Job and ping statuses
exceptions/     Application exceptions
mappers/        Entity-to-DTO mapping
models/         JPA entities
repositories/   Spring Data repositories
security/       Authenticated principal implementation
services/       Application and domain logic
validations/    Custom form validation
```

Database migrations are located in `src/main/resources/db/migration`, and Thymeleaf templates are located in `src/main/resources/templates`.

## Production status

Heartbeat Monitor is not production-ready yet. Before a live deployment, it still needs production configuration, HTTPS, database backups, broader automated test coverage, ping retention, endpoint rate limiting, and notifications for failing or missed jobs.

## License

This project is licensed under the [MIT License](LICENSE).
