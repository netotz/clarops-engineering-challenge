# Assessment notes

## Problem understanding

Build a distributed event watchdog on the Spring Boot and PostgreSQL starter. Budget 3–4 hours.

- `POST /events` receives events by `traceId`. Required fields are `eventId`, `traceId`,
  `eventName`, `result` (`SUCCESS` or `ERROR`), and `occurredAt`. An event may specify
  `nextExpectedEvent` and `nextEventTtlSeconds`, set `isFinal`, or carry `metadata`.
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

| Scenario | Status after processing |
| --- | --- |
| First non-final event without a next expectation | `STARTED` |
| First non-final event with a next expectation | Initialize to `STARTED`, then set `WAITING_OTHER_EVENT` within the same ingestion transaction |
| Event with `isFinal = true`, whether the trace is new or existing | `COMPLETED` |
| GET finds an expired waiting trace | Persist and return `TTL_EXPIRED_FOR_EVENT` |

`nextEventTtlSeconds` is the time window for the next expected event. Evaluate expiry on GET,
using the latest event by descending `occurredAt`. Index events by trace key and timestamp for
that lookup. Keep completed traces out of expiry evaluation.

Keep the boolean and name it `isFinal` in the planned API. The assessment example uses
`finalEvent`. A null next expectation can still leave a trace `STARTED`. Use event names for
tracing. Keep `result` in the contract and defer any effect it may have on transitions.

### Open decisions

TTL clock origin and boundary, equal timestamps, duplicate and out-of-order events, expected
and unexpected arrivals on existing traces, late arrivals, post-completion behavior, unknown
traces, and concurrency. Resolve the starter's `/api` prefix against the specified routes.

- Omit event metadata from the MVP to focus on trace tracking. Use JSON if flexible metadata
  is added later.
- Use the existing Spring Data JPA and Hibernate stack for persistence. Keep SQL as the schema
  source and map API records to JPA entities. Controllers call services, which use Spring Data
  repository interfaces directly for database access.
- Start the trace response model with the assessment example fields: `traceId`, `status`,
  `lastEventName`, `lastEventResult`, `nextExpectedEvent`, `nextExpectedBefore`, and
  `eventsReceived`.

## Run and validate

See the [original setup guide](../SETUP.md) or the [Windows guide](../WINDOWS_SETUP.md).
Add Hurl commands and request and response examples after the endpoints are implemented.

