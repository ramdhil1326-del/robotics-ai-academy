#!/bin/sh
# Production entrypoint.
#
# When Render injects POSTGRES_URL (fromDatabase connectionString) plus
# QUARKUS_DATASOURCE_USERNAME / QUARKUS_DATASOURCE_PASSWORD (fromDatabase
# user / password), translate the URL into a JDBC one and let the app use
# the persistent Postgres. Flyway then creates the schema only on the very
# first boot (it records applied migrations in flyway_schema_history) and
# skips it on every later boot.
#
# Without POSTGRES_URL (running the image locally), fall back to the
# in-memory H2 defaults in application.properties.
if [ -n "$POSTGRES_URL" ]; then
    # POSTGRES_URL looks like postgres://user:password@host:port/db
    # Strip the scheme and the embedded credentials (up to the last @, so
    # passwords containing @ or : still work) -> host:port/db.
    HOSTPORT_AND_DB="${POSTGRES_URL##*@}"
    export QUARKUS_DATASOURCE_DB_KIND=postgresql
    export QUARKUS_DATASOURCE_JDBC_URL="jdbc:postgresql://${HOSTPORT_AND_DB}"
fi

exec java -jar quarkus-app/quarkus-run.jar
