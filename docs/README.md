# Assessment notes

## Problem understanding

Build a distributed event watchdog on the Spring Boot and PostgreSQL starter. Budget 3–4 hours.

- `POST /events` receives events by `traceId`. Required fields are `eventId`, `traceId`,
  `eventName`, `result` (`SUCCESS` or `ERROR`), and `occurredAt`. An event may specify
  `nextExpectedEvent` and `nextEventTtlSeconds`, set `finalEvent`, or carry `metadata`.
- `GET /traces/{traceId}/status` returns `STARTED`, `WAITING_OTHER_EVENT`,
  `TTL_EXPIRED_FOR_EVENT`, or `COMPLETED`. A matching event advances the flow. A final event
  completes it even with an `ERROR` result. TTL can be evaluated when status is read.
- Add schema DDL under `docker/init-scripts/db/`. Use the existing stack. Brokers, schedulers,
  alert delivery, authentication, UI, and migration tooling are outside the MVP.

## Assessment deliverables

- Break down work before implementation in [TASKS.md](TASKS.md) and record AI assistance in
  [AI_USAGE.md](AI_USAGE.md) and [PROMPTS.md](PROMPTS.md).
- Add unit tests for core rules and Hurl E2E tests for all four statuses and applicable edge
  cases. Validate through the public HTTP API and pass all Hurl scenarios.
- Document run commands, request and response examples, assumptions, and trade-offs. The
  submission checklist calls for an updated root README. Develop that material here.
- Submit the fork URL with reviewer access.

## Assumptions, decisions, and trade-offs

### Trace lifecycle draft

Use **trace status** throughout. POST requires the caller's `traceId`. The trace table has a
database-generated numeric primary key and a unique external `traceId`. Trace creation is an
internal service operation.

| Scenario | Status after processing | Lifecycle log |
| --- | --- | --- |
| Latest non-final event has no next expectation | Clear the named wait and set `STARTED`. Keep its deadline if it provides a TTL. | Creation or change to `STARTED` |
| Latest non-final event by `occurredAt` has a next expectation and TTL | Set or replace the active wait and report `WAITING_OTHER_EVENT`, including after expiry | Creation or change to waiting, including recovery |
| Event with `isFinal = true` on a new or non-completed trace | `COMPLETED` | Creation or change to completed, including recovery |
| POST to a completed trace | Return HTTP 409 before saving the event. Preserve `COMPLETED`. | Rejection |
| GET finds a completed or already expired trace | Return the stored status unchanged | No transition message |
| GET finds an expired deadline on a `STARTED` or `WAITING_OTHER_EVENT` trace | Persist and return `TTL_EXPIRED_FOR_EVENT` | Change to expired |

`nextEventTtlSeconds` is the time window for the next event. Use the event with the greatest
`occurredAt`. For equal timestamps, use the greatest generated event row `id`. Add that
event's TTL to its timestamp when it sets the active expectation. GET evaluates the stored
deadline on `STARTED` and `WAITING_OTHER_EVENT` if a TTL exists. The deadline is expired
when the service clock reaches or passes it. With a TTL but no expected name, any next event can
advance the trace. A delayed event can establish a deadline that has already
passed. This preserves the producer's time window and assumes producer timestamps are reliable
enough for the MVP. A receipt-time clock would grant a full window after ingestion, even for
delayed events. A new event can advance an expired trace on POST. `COMPLETED` is immutable.

Favor continued ingestion in this MVP. Accept late, unexpected, and repeated submissions on
non-completed traces. Store each accepted submission as a separate event row, even if the
supplied `eventId` repeats. Use a database-generated `BIGINT` identity primary key named
`id` and store the caller's value in `event_id`. Skip duplicate detection.
The assessment describes `eventId` as unique. This draft treats it as a caller-supplied
identifier and counts accepted submissions in `eventsReceived`. A production system might
already have a canonical event store and track receipt attempts separately. This MVP uses
one events table for accepted submissions and their history.

The event table stores the external trace ID directly so ingestion can persist an event
before trace creation is wired. SQL owns the schema. `models.event.Event` and `models.trace.Trace`
serve as both JSON models and JPA entities. Database IDs and the trace version are hidden
from JSON. The trace's event-derived response fields are JPA-transient.

Keep route handlers and services with their watchdog feature in `features.event` or
`features.trace`. Both features can use the shared models without depending on each other's
packages. Retain the starter's health feature to verify PostgreSQL can serve the seeded row
using the setup guides.

[Spring Boot code layout](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html)
· [Vertical Slice Architecture](https://www.jimmybogard.com/vertical-slice-architecture/)

Track one active expectation in event-time order. Keep all accepted events in history.
A later-arriving non-final event with an earlier `occurredAt` does not replace the current
expectation. An accepted final event still completes the trace.

Log actual status changes, accepted late arrivals, and `ERROR` results. An arrival is logged
as late when the service receives it at or after the previous deadline. The log timestamp
does not affect event ordering or acceptance. Expiry recovery can transition to started,
waiting, or completed. An error result has no effect on trace status.

Use `isFinal` in Java and retain the assessment's JSON field `finalEvent`. Default an
omitted `finalEvent` to false. A missing next expectation leaves the
trace open. Use event names for tracing. Keep `result` in the contract and defer any effect
it may have on transitions.

### Input validation

- Require non-blank IDs and event name, a supported result, and `occurredAt`. The timestamp
  and computed deadline must fall within ISO years 0001–9999 so they can round-trip as
  four-digit-year timestamps.
- A supplied TTL must be a non-negative integer. Zero expires at `occurredAt`. A TTL
  without a named expectation still sets a deadline for any next event.
- A supplied next expectation cannot be blank. Without a TTL, it does not set a timed
  wait and the trace remains open as `STARTED`. Invalid requests return HTTP 400.

- Omit event metadata from the MVP to focus on trace tracking. Use JSON if flexible metadata
  is added later.
- Use the existing Spring Data JPA and Hibernate stack for persistence. Keep SQL as the schema
  source and use the shared model classes. Controllers call services, which use Spring Data
  repository interfaces directly for database access.
- Start the trace response model with the assessment example fields: `traceId`, `status`,
  `lastEventName`, `lastEventResult`, `nextExpectedEvent`, `nextExpectedBefore`, and
  `eventsReceived`.

### Overlapping GET and POST

Use a conditional PostgreSQL update for expiry. Match the trace version and eligible status
observed by GET. Advance the version with each POST that changes trace state. If the expiry
update affects zero rows, re-read and evaluate the current state before responding. Log expiry
only when the update succeeds.

### Logging

Use Spring Boot's existing logger with a local plain-text file from the first endpoint slice.
Add endpoint diagnostics, service outcomes, and lifecycle messages alongside those features.
Include trace and event IDs when available. Log late arrivals and accepted error results
independently of status changes. Treat the file as diagnostic history.

[Spring Boot logging](https://docs.spring.io/spring-boot/4.0/reference/features/logging.html)

## Test matrix

Start with one case per distinct behavior. Extend the same Hurl flows across slices.
Use a controlled clock for TTL and a controlled database interleaving for the expiry race.

| Case | Test | Scenario | Expected result |
| --- | --- | --- | --- |
| GET-1 | Hurl, file check | Call the GET scaffold | Empty HTTP 200. Local log includes the trace ID. |
| POST-1 | Hurl | Send event JSON to the POST scaffold | HTTP 501. |
| GET-2 | Unit, Hurl | GET uses a stub trace | Return the stub's trace status. |
| POST-2 | Unit, Hurl | Send JSON with `finalEvent` set or omitted, or omit a required field | Map `finalEvent` to `isFinal`, default omission to false, return 501 for valid input, and return 400 for missing required input. |
| DB-1 | PostgreSQL | Initialize the schema and save two events with the same external ID | Both mappings work. Rows have distinct generated IDs and the same supplied ID. |
| DB-2 | Hurl; PostgreSQL if needed | POST an event for a seeded trace, then GET it | Return the existing trace and show the event count growing. If the count is unavailable, verify the event row with a focused database check. |
| DB-3 | Hurl | GET a trace ID that has no trace row | HTTP 404. |
| TRACE-1 | Unit, Hurl | First non-final event has no next expectation or TTL | Create the trace. GET returns `STARTED` with no deadline. |
| TRACE-2 | Unit, PostgreSQL, Hurl | First non-final event defines an expectation and TTL | GET returns `WAITING_OTHER_EVENT` with the expected name and deadline. |
| TRACE-3 | Unit | First event is final | Create the trace as `COMPLETED`. |
| TRACE-4 | Unit, Hurl | An event for an existing trace is final with `result = ERROR` | Reuse the trace and return `COMPLETED`. Preserve the event result. |
| TTL-1 | Unit, Hurl | The named event does not arrive within TTL | GET returns waiting before the deadline and persists expiry at or after it. A repeated GET returns the stored expiry. |
| TTL-2 | Unit, Hurl | A first event supplies TTL without an expected name | GET returns `STARTED` before the deadline and `TTL_EXPIRED_FOR_EVENT` after it. |
| TTL-3 | Unit | The producer timestamp plus TTL is already past on arrival | The first GET reports expiry based on `occurredAt`. |
| TTL-4 | Unit | GET finds a completed trace whose former deadline has passed | Return `COMPLETED` without an expiry write. |
| TTL-5 | PostgreSQL | POST replaces a wait after GET reads its deadline and before GET writes expiry | The expiry update affects zero rows. GET re-reads the trace and the new wait remains intact. |
| DONE-1 | PostgreSQL, Hurl | POST to a completed trace, then GET it | POST returns HTTP 409. Status and event count stay unchanged. |
| NEXT-1 | Hurl | The expected event arrives on time and names a successor | Stay waiting with the new name and deadline. |
| NEXT-2 | Hurl | A later non-final event has no successor | Clear the named wait and return `STARTED`. Keep a deadline if the event supplies TTL. |
| NEXT-3 | Hurl | An unexpected event on a non-expired trace supplies a successor | Accept it and replace the active expectation. |
| LATE-1 | PostgreSQL, Hurl | The matching event arrives after expiry and supplies a successor | Accept it and return `WAITING_OTHER_EVENT` with the new deadline. |
| LATE-2 | PostgreSQL, Hurl | An unexpected event arrives after expiry with no successor | Accept it and return `STARTED`. |
| LATE-3 | PostgreSQL, Hurl | A final event arrives after expiry | Accept it and return `COMPLETED`. |
| ORDER-1 | PostgreSQL, Hurl | A later-arriving non-final event has an earlier `occurredAt` | Count the event. Preserve the expectation and deadline from the newer occurrence. |
| ORDER-2 | PostgreSQL, Hurl | Two events share `occurredAt` and external `eventId` but set different expectations | Store both. Use the expectation from the greater generated row ID. |
| REPEAT-1 | Hurl | Submit identical event JSON twice to a non-completed trace | Accept both. The event count grows by two. |

HTTP validation tests cover accepted and rejected values for the timestamp, TTL, and
expectation name. Keep Hurl assertions on public responses.

## Run and validate

Reset the disposable local PostgreSQL volume after changes to the schema. Stop Spring Boot
first. From the repository root, run:

```powershell
docker compose --env-file docker/.env -f docker/docker-compose.yml down -v
docker compose --env-file docker/.env -f docker/docker-compose.yml up -d --wait
```

`down -v` deletes local database rows. Startup recreates the schema and seeds the health row.
Run `mvn test` after PostgreSQL is healthy. The Hurl command seeds the smoke trace separately.

See the [original setup guide](../SETUP.md) or the [Windows guide](../WINDOWS_SETUP.md).
With the service running, seed the test trace and run the HTTP checks from the repository root.
See the [Windows Hurl instructions](../WINDOWS_SETUP.md#run-hurl-manually) for the fixture command.

```text
hurl --test --variable base_url=http://localhost:8080 hurl/trace.hurl hurl/event-ingestion.hurl
```

GET returns HTTP 200 with the stored trace and its event count, or HTTP 404 for an
unknown trace. POST returns HTTP 201 after saving the event, HTTP 400 for invalid input,
or HTTP 409 if the trace is completed.
POST creates a missing trace, applies the latest event's wait, or completes it for a final event.
GET persists expiry when it observes a passed deadline. Use the Windows Hurl command for the
lifecycle and expiry tests with fresh trace IDs per run.

[GitHub Actions CI](../.github/workflows/ci.yml) runs Maven on JDK 21 and the full Hurl
suite on push and pull request. Each run initializes a fresh PostgreSQL service from the
same schema and fixtures used locally.

