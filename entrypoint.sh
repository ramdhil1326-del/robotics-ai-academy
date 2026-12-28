#!/bin/sh
# Production entrypoint.
#
# The image is built with the Postgres driver baked in (Dockerfile sets
# QUARKUS_DATASOURCE_DB_KIND=postgresql — db-kind is a Quarkus *build-time*
# property, so it cannot be changed here at runtime). When Render injects
# POSTGRES_URL (fromDatabase connectionString), translate it into a JDBC
# URL. Credentials arrive separately as QUARKUS_DATASOURCE_USERNAME /
# QUARKUS_DATASOURCE_PASSWORD (runtime properties, read by
# application.properties). Flyway then creates the schema only on the very
# first boot (it records applied migrations in flyway_schema_history) and
# skips it on every later boot.
if [ -n "$POSTGRES_URL" ]; then
    # POSTGRES_URL looks like postgres://user:password@host:port/db
    # Strip the scheme and the embedded credentials (up to the last @, so
    # passwords containing @ or : still work) -> host:port/db.
    HOSTPORT_AND_DB="${POSTGRES_URL##*@}"
    export QUARKUS_DATASOURCE_JDBC_URL="jdbc:postgresql://${HOSTPORT_AND_DB}"
fi

exec java -jar quarkus-app/quarkus-run.jar
