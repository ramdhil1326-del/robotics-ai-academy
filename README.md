# RoboTech Academy – Robotics Classes

A web application for teaching robotics to students: a server-rendered JSON API
plus a single-page front end, built with **Quarkus** (Java 17, Jakarta REST),
**Hibernate ORM** and **Flyway**. The front end is served as static resources by
the same JVM process.

## Features

- **Courses & fees** – three levels: Basic, Intermediate, Advanced Robotics
- **Registration & login** – session-based auth with BCrypt password hashing and
  cookie-based CSRF protection
- **Enrollment** – pay-later workflow with payment status tracking
- **Exams** – per-course final exam, instant pass/fail result
- **Internships** – eligibility check (score + experience) and certificate
- **Audit log** – enrollment and payment events

## Pages

- **Home** – Overview and course levels
- **Courses & Fees** – three levels: Basic, Intermediate, Advanced Robotics
- **Demo Videos** – YouTube video embeds
- **Register** – student registration and enrollment
- **My Account** – login, dashboard, enrollment status
- **Exam & Certificate** – final exam, instant certificate on pass
- **R&D Lab** – research projects
- **Internship** – eligibility and internship certificate

## Requirements

- **JDK 17**
- **Maven 3.9+** (a Maven wrapper is checked in, see below)

The database is **H2 in-memory** by default, so no external database is needed to
run locally. PostgreSQL support is included; in production the Render
blueprint (`render.yaml`) provisions a persistent Postgres and the Docker
entrypoint (`entrypoint.sh`) switches the app to it via the `POSTGRES_URL`,
`QUARKUS_DATASOURCE_USERNAME` and `QUARKUS_DATASOURCE_PASSWORD` environment
variables. Locally, set the same variables (or `QUARKUS_DATASOURCE_JDBC_URL`
directly) to run against a real Postgres instead of H2.

## Running

Run in dev mode (live reload):

```
mvn quarkus:dev
```

Or build a runnable JAR:

```
mvn package
java -jar target/quarkus-app/quarkus-run.jar
```

The app listens on `http://localhost:8080`. The SPA is served at `/`
(`index.html`), and the API under `/api/**`. The database schema is created
automatically by Flyway on startup.

## Tests

Run the end-to-end API tests (Quarkus + REST Assured):

```
mvn test
```

## Hosting

The whole site is one web service: the Quarkus app serves the SPA at `/` and
the API under `/api/**`, so a single instance hosts everything.

**Render (recommended)** — the repo ships a blueprint, `render.yaml`, with a
free-tier web service (Maven build, `java -jar` start, `/q/health` health
check, auto-deploy on push to `main`). To use it:

1. Open [render.com](https://render.com) → dashboard → **New** → **Blueprint**.
2. Connect the `robotics-ai-academy` repository.
3. Select the `mn-robotics` service; Render provisions, builds and
   deploys it.

The port honors the `PORT` environment variable Render assigns
(`quarkus.http.port=${PORT:8080}`); locally it defaults to `8080`.

**GitHub Pages** — the UI is *also* published as static files by the
`deploy-ui` job in `.github/workflows/deploy.yml`
(source: `src/main/resources/META-INF/resources`). That copy is the UI shell
only: `app.js` calls the API with relative paths, so it needs the backend
running to be functional.

## Layout

- `src/main/java/com/robotech/academy/web` – JAX-RS resources and the
  security/CSRF filter
- `src/main/java/com/robotech/academy/service` – business logic
- `src/main/java/com/robotech/academy/repository` – JPA repositories
- `src/main/java/com/robotech/academy/domain` – entities
- `src/main/resources/db/migration` – Flyway migrations
- `src/main/resources/META-INF/resources` – static SPA (index.html, app.js,
  style.css)

## Customization

- `src/main/java/com/robotech/academy/config/ContentConfig.java` – course
  catalogue, fees, modules, exam questions, demo videos
- `src/main/resources/application.properties` – pass mark, datasource, ports

## Notes

- Locally, accounts and enrollments live in the in-memory H2 database and are
  lost on restart. In production the Render blueprint uses a persistent
  Postgres, so data survives redeploys: Flyway creates the schema once (it
  records applied migrations in `flyway_schema_history`) and skips it on
  every subsequent boot.
- Payment is demo mode only (no real payment integration).
- Passwords are stored as BCrypt hashes – never in plain text.

## License

MIT
