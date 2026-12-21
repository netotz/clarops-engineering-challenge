# Local setup and testing

The application uses the starter's Spring Boot and Docker Compose setup. Run commands
from the repository root. The examples use Bash on Linux or macOS. For PowerShell,
see the [Windows guide](../WINDOWS_SETUP.md).

## Prerequisites

- JDK 21
- A running Docker Engine with the Docker Compose plugin
- [Hurl](https://hurl.dev/docs/installation.html) on PATH for end-to-end tests

The included Maven wrapper supplies Maven.

## Start the application

```bash
[ -f docker/.env ] || cp docker/example.env docker/.env
docker compose --env-file docker/.env -f docker/docker-compose.yml up -d --wait
./mvnw spring-boot:run
```

The template matches the application's default PostgreSQL settings. If you change the
port, database, or credentials, update `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
or `SPRING_DATASOURCE_PASSWORD` to match.

Keep Spring Boot running. In a second terminal, check the database-backed health endpoint.

```bash
curl -fsS http://localhost:8080/health
```

Expect `clarops sr engineer challenge`. The watchdog endpoints are `POST /events` and
`GET /traces/{traceId}/status`.

## Run Maven tests

Keep PostgreSQL running. Maven starts the application contexts it needs for testing.

```bash
./mvnw test
```

## Run the full Hurl suite

Keep the application running on port 8080. This block seeds the smoke trace, generates
fresh trace IDs, and runs every `.hurl` file. The date helper supports GNU and BSD `date`.

```bash
(
    set -e
    docker compose --env-file docker/.env -f docker/docker-compose.yml exec -T \
        challenge-postgresql sh -c 'PGPASSWORD="$POSTGRESQL_PASSWORD" psql -h localhost -U "$POSTGRESQL_USERNAME" -d "$POSTGRESQL_DATABASE" -v ON_ERROR_STOP=1' \
        < hurl/fixtures/seed-trace.sql

    iso_utc() {
        date -u -d "@$1" '+%Y-%m-%dT%H:%M:%SZ' 2>/dev/null ||
            date -u -r "$1" '+%Y-%m-%dT%H:%M:%SZ'
    }

    now=$(date +%s)
    hurl --test --variable base_url=http://localhost:8080 \
        --variable "run_id=$now-$$-$RANDOM" \
        --variable "occurred_at=$(iso_utc "$((now - 1))")" \
        --variable "final_occurred_at=$(iso_utc "$now")" \
        --variable "expired_occurred_at=$(iso_utc "$((now - 60))")" \
        hurl/*.hurl
)
```

## Stop or reset PostgreSQL

Stop Spring Boot with Ctrl+C. To stop PostgreSQL and keep its data, run:

```bash
docker compose --env-file docker/.env -f docker/docker-compose.yml stop
```

After a schema change, reset the disposable local database. `down -v` deletes its stored
events and traces. Startup recreates the schema and the health seed.

```bash
docker compose --env-file docker/.env -f docker/docker-compose.yml down -v
docker compose --env-file docker/.env -f docker/docker-compose.yml up -d --wait
```
