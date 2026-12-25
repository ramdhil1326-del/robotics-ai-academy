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
run locally. PostgreSQL support is included; configure it via the
`quarkus.datasource.*` properties in `src/main/resources/application.properties`.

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

- Accounts and enrollments live in the (in-memory) database. Use a persistent
  datasource (e.g. PostgreSQL) for deployments.
- Payment is demo mode only (no real payment integration).
- Passwords are stored as BCrypt hashes – never in plain text.

## License

MIT
