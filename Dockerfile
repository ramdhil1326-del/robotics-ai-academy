# Build stage: Maven is preinstalled in this image, so the wrapper's
# dist download (which fails on rate-limited egress IPs) is avoided.
FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/quarkus-app/quarkus-run.jar app.jar

# Render assigns the listening port via the PORT env var; Quarkus reads
# it from quarkus.http.port=${PORT:8080} in application.properties.
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
