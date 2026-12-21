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
| POST to a completed trace | Reject before writing and preserve `COMPLETED` | Rejection |
| GET finds a completed or already expired trace | Return the stored status unchanged | No transition message |
| GET finds an expired deadline on a `STARTED` or `WAITING_OTHER_EVENT` trace | Persist and return `TTL_EXPIRED_FOR_EVENT` | Change to expired |

`nextEventTtlSeconds` is the time window for the next event. Use the event with the greatest
`occurredAt`. For equal timestamps, use the greatest generated event row `id`. Add that
event's TTL to its timestamp. GET evaluates the deadline on `STARTED` and
`WAITING_OTHER_EVENT` if a TTL exists. With a TTL but no expected name, any next event can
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

Track one active expectation in event-time order. Keep all accepted events in history.
A later-arriving non-final event with an earlier `occurredAt` does not replace the current
expectation. An accepted final event still completes the trace.

Log actual status changes, accepted late arrivals, and `ERROR` results. Expiry recovery can
transition to started, waiting, or completed. An error result has no effect on trace status.

Use `isFinal` in Java and retain the assessment's JSON field `finalEvent`. Default an
omitted `finalEvent` to false. A missing next expectation leaves the
trace open. Use event names for tracing. Keep `result` in the contract and defer any effect
it may have on transitions.

### Open decisions

TTL boundary and unknown traces.
Resolve the starter's `/api` prefix against the specified routes.

- A missing TTL provides no expiry deadline. Confirm whether an expectation without a TTL
  enters `WAITING_OTHER_EVENT` indefinitely. The assessment describes the timed wait case.

- Omit event metadata from the MVP to focus on trace tracking. Use JSON if flexible metadata
  is added later.
- Use the existing Spring Data JPA and Hibernate stack for persistence. Keep SQL as the schema
  source and map API records to JPA entities. Controllers call services, which use Spring Data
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

## Run and validate

See the [original setup guide](../SETUP.md) or the [Windows guide](../WINDOWS_SETUP.md).
Add Hurl commands and request and response examples after the endpoints are implemented.

