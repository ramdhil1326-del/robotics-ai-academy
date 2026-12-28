# Build stage: Maven is preinstalled in this image, so the wrapper's
# dist download (which fails on rate-limited egress IPs) is avoided.
FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# db-kind is a BUILD-time property in Quarkus: it selects the JDBC driver
# that gets baked into the app. This image targets production Postgres
# (see entrypoint.sh), so build with the Postgres driver. Local dev and
# tests still build without the env var and keep the H2 default.
RUN QUARKUS_DATASOURCE_DB_KIND=postgresql mvn -B -DskipTests package

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app
# Quarkus' quarkus-run.jar is a thin launcher that needs the whole
# quarkus-app/ directory (lib/, quarkus/, ...) beside it.
COPY --from=build /app/target/quarkus-app /app/quarkus-app
COPY entrypoint.sh /entrypoint.sh

# Render assigns the listening port via the PORT env var; Quarkus reads
# it from quarkus.http.port=${PORT:8080} in application.properties.
EXPOSE 8080
# entrypoint.sh switches the datasource from in-memory H2 to the
# persistent Postgres when Render injects POSTGRES_URL.
CMD ["sh", "/entrypoint.sh"]
