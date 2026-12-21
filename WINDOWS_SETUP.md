# Run the starter on Windows

Use PowerShell from the repository root. Open a fresh window after installing the tools so it picks
up the new PATH.

## Check the tools

Start Docker Desktop and wait for its engine to come up. Run these commands:

```powershell
java -version
javac -version
mvn -v
docker --version
docker compose version
docker info --format '{{.ServerVersion}}'
```

Java, `javac`, and the runtime reported by Maven should all be version 21. The last Docker command
should print the server version. If an older Java still appears, point this session at the
installed JDK 21:

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -v
```

## Start the application

```powershell
if (-not (Test-Path -LiteralPath 'docker/.env')) {
    Copy-Item -LiteralPath 'docker/example.env' -Destination 'docker/.env'
}
mvn spring-boot:run
```

Keep this terminal open. Spring Boot starts PostgreSQL through Docker Compose and waits for it to
become healthy. The first run may need to download Maven dependencies and the PostgreSQL image.
The template matches the starter's datasource settings. If you change the database settings in
`docker/.env`, match them with `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and
`SPRING_DATASOURCE_PASSWORD` in the shell that runs Maven.

## Verify the health endpoint

In a second PowerShell window, run:

```powershell
curl.exe -i --fail-with-body http://localhost:8080/api/health
```

Expect HTTP 200 and the body `clarops sr engineer challenge`. The endpoint reads the seeded
PostgreSQL row, so this checks both the application and its database connection.

With PostgreSQL still running, run the Spring context test from the repository root:

```powershell
mvn test
```

## Run Hurl manually

If the schema changed, [reset the local PostgreSQL volume](docs/README.md#run-and-validate)
before starting Spring Boot. Keep `mvn spring-boot:run` open, then paste this block into a
second PowerShell window at the repository root:

```powershell
& {
    Get-Content -Raw hurl/fixtures/seed-trace.sql | docker compose --env-file docker/.env -f docker/docker-compose.yml exec -T challenge-postgresql sh -c 'PGPASSWORD="$POSTGRESQL_PASSWORD" psql -h localhost -U "$POSTGRESQL_USERNAME" -d "$POSTGRESQL_DATABASE" -v ON_ERROR_STOP=1'
    if ($LASTEXITCODE -ne 0) { throw 'Could not seed the Hurl fixture.' }

    $runId = [guid]::NewGuid().ToString('N')
    $now = [DateTimeOffset]::UtcNow
    hurl --test --variable base_url=http://localhost:8080/api --variable "run_id=$runId" --variable "occurred_at=$($now.AddSeconds(-1).ToString('o'))" --variable "final_occurred_at=$($now.ToString('o'))" --variable "expired_occurred_at=$($now.AddMinutes(-1).ToString('o'))" hurl/trace.hurl hurl/event-ingestion.hurl hurl/trace-lifecycle.hurl hurl/trace-expiry.hurl hurl/trace-advancement.hurl
}
```

## Start or stop PostgreSQL separately

Run the following from the repository root if you want to start PostgreSQL before running the test
or if automatic startup fails:

```powershell
docker compose --env-file docker/.env -f docker/docker-compose.yml up -d --wait
docker compose --env-file docker/.env -f docker/docker-compose.yml ps
```

Use Ctrl+C in the Maven terminal to stop the application. Stop PostgreSQL and retain its data with:

```powershell
docker compose --env-file docker/.env -f docker/docker-compose.yml stop
```

