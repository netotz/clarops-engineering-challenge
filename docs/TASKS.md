# Draft development iterations

Keep the project runnable and the current tests passing after each slice. Replace scaffold
expectations as the endpoints gain behavior.

1. **GET route scaffold.** Add `GET /traces/{traceId}/status` with an empty HTTP 200.
   Configure Spring Boot to write plain-text logs to a local file. Log the GET request with
   its trace ID. Test: `GET-1`.
2. **POST route scaffold.** Add `POST /events` with HTTP 501 while ingestion is unimplemented.
   Log the POST request and its scaffold response. Test: `POST-1`.
3. **Trace model and GET response.** Define a Java `Trace` class with the seven trace response fields
   in the assessment notes. Wire GET to return a trace status from an in-memory stub. Add a
   unit test that supplies a fake trace and checks the returned status. Replace the empty-body
   assertion in the GET smoke test. Test: `GET-2`.
4. **Event model and POST input.** Define a Java `Event` class with caller-supplied `eventId`
   and Java field `isFinal` mapped from JSON `finalEvent`. Keep the generated event row
   `id` internal. Wire POST to the model and extend the POST smoke test.
   Omit metadata. Test: `POST-2`.

5. **Database schema and ORM mappings.** Add trace and event tables to
   `docker/init-scripts/db/01-init-schema.sql`. Map ordinary Java `@Entity` classes with
   Jakarta Persistence and Hibernate. Use the same `Trace` and `Event` classes for JSON and
   persistence. Keep database-only fields out of the HTTP contract.
   Give the event table a database-generated `BIGINT` identity primary key named `id`.
   Store the caller's `eventId` in `event_id` and allow repeated values. Index the trace key
   with `occurred_at DESC, id DESC` for latest-event lookups.
   Define keys and constraints so the next slice can insert an event before trace creation
   is implemented. Test: `DB-1`.
6. **Service layer and persistence.** Wire the controllers to a service. The GET method
   looks up a trace by ID and returns it. The POST method saves the validated event.
   Log trace lookup and event persistence
   outcomes in the service, including accepted `ERROR` results. Use Spring Data
   `JpaRepository` interfaces as in the starter's health feature. Replace the scaffold
   expectations with real persistence behavior. Tests: `DB-2` and `DB-3`.
7. **Find or create a trace and update its status.** Add an internal service method that finds or creates
   the trace by its required external `traceId`. Use a database-generated numeric primary key
   and a unique external `traceId`. Initialize new traces to `STARTED`. For every event,
   evaluate status changes after finding or creating the trace. Mark it `COMPLETED` when
   `isFinal` is true. A first non-final event with a next expectation moves the trace to
   `WAITING_OTHER_EVENT` in the same transaction. A first non-final event with no next
   expectation leaves it `STARTED`. Log trace creation and actual status changes.
   Tests: `TRACE-1` through `TRACE-4`.
8. **Expire traces on read.** After lookup, return `COMPLETED` and
   `TTL_EXPIRED_FOR_EVENT` unchanged. Evaluate the stored deadline for `STARTED` and
   `WAITING_OTHER_EVENT`. POST calculates it from `occurredAt` plus TTL when it sets the
   active expectation. Expire at the deadline or later. Persist expiry
   with a conditional PostgreSQL update matching the observed trace version and eligible status.
   If the update changes zero rows, reload the trace and evaluate the current state. Log expiry
   only when written. Tests: `TTL-1` through `TTL-5`.
9. **Protect completed traces.** Reject POST to a completed trace before writing an event
   or changing trace state. Log the rejection and return HTTP 409. Test: `DONE-1`.
10. **Advance traces on subsequent events.** Accept matching and unexpected events on
    non-completed traces, including after expiry. A final event completes the trace. A
    non-final event updates the active wait only if it wins the timestamp and row ID ordering.
    If it has no next expectation, clear the named wait and set `STARTED`, keeping its
    deadline if it supplies a TTL. Log actual status changes,
    including expiry recovery, and accepted late arrivals. Store each accepted submission,
    including repeated IDs. Tests: `NEXT-1` through `NEXT-3`, `LATE-1` through `LATE-3`,
    `ORDER-1`, `ORDER-2`, and `REPEAT-1`.
11. **Add the reviewer index.** Link the solution notes, development tasks, AI usage,
    prompt summaries, and testing guidance from the top of the root README. Preserve
    the original assessment text. Verify that each link resolves.
12. **Validate event input and match the specified routes.** Check optional expectation
    names, whole non-negative TTL values, and whether the event timestamp and computed
    deadline are representable. Cover accepted and rejected values for each modified
    field. Remove the starter's global `/api` prefix and verify POST, GET, and health
    use the root paths.
13. **Automate verification in GitHub Actions.** Provision PostgreSQL on the runner, apply
    the schema and Hurl fixtures, run Maven tests on JDK 21, start Spring Boot, and run
    every Hurl scenario against the live service on pushes and pull requests.
14. **Document local setup and testing.** Add a guide for starting PostgreSQL and Spring Boot,
    running Maven tests, and running the full Hurl suite. Link it from the root index.

See the [test matrix](README.md#test-matrix) for expected results. Refine the open lifecycle
rules before implementing the affected slices.
