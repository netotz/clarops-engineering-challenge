# Draft development iterations

Keep the project runnable and the current tests passing after each slice. Replace scaffold
expectations as the endpoints gain behavior.

1. **GET route scaffold.** Add `GET /traces/{traceId}/status` with an empty HTTP 200.
   Configure Spring Boot to write plain-text logs to a local file. Log the GET request with
   its trace ID. Add a Hurl smoke test and check that the message reaches the file.
2. **POST route scaffold.** Add `POST /events` with HTTP 501 while ingestion is unimplemented.
   Log the POST request and its scaffold response. Add a Hurl smoke test that sends example
   event JSON and checks the response.
3. **Trace model and GET response.** Define a Java `record` with the seven trace response fields
   in the assessment notes. Wire GET to return a trace status from an in-memory stub. Add a
   unit test that supplies a fake trace and checks the returned status. Update the Hurl test
   to assert the status in the response.
4. **Event model and POST input.** Define a Java `record` with caller-supplied `eventId`
   and Java field `isFinal` mapped from JSON `finalEvent`. Keep the generated event row
   `id` in the persistence model. Wire POST to the record and exercise the typed input in
   the unit and Hurl tests. Omit metadata.

5. **Database schema and ORM mappings.** Add trace and event tables to
   `docker/init-scripts/db/01-init-schema.sql`. Map ordinary Java `@Entity` classes with
   Jakarta Persistence and Hibernate. Keep the records from slices 3 and 4 as API contracts.
   Give the event table a database-generated `BIGINT` identity primary key named `id`.
   Store the caller's `eventId` in `event_id` and allow repeated values. Index the trace key
   with `occurred_at DESC, id DESC` for latest-event lookups.
   Define keys and constraints so the next slice can insert an event before trace creation
   is implemented. Verify the schema and mappings against PostgreSQL.
6. **Service layer and persistence.** Wire the controllers to a service. The GET method
   looks up a trace by ID and maps it to the response record. The POST method maps the
   request record to an event entity and saves it. Log trace lookup and event persistence
   outcomes in the service, including accepted `ERROR` results. Use Spring Data
   `JpaRepository` interfaces as in the starter's health feature. Add or extend one Hurl
   scenario on a seeded trace.
   POST an event for its `traceId`, then GET that trace and assert its ID and an observable
   write effect such as an increased `eventsReceived` count. If GET does not expose the write
   in this slice, verify the event row with one focused PostgreSQL integration check.
7. **Find or create a trace and update its status.** Add an internal service method that finds or creates
   the trace by its required external `traceId`. Use a database-generated numeric primary key
   and a unique external `traceId`. Initialize new traces to `STARTED`. For every event,
   evaluate status changes after finding or creating the trace. Mark it `COMPLETED` when
   `isFinal` is true. A first non-final event with a next expectation moves the trace to
   `WAITING_OTHER_EVENT` in the same transaction. A first non-final event with no next
   expectation leaves it `STARTED`. Log trace creation and actual status changes. Test
   those outcomes and completion of an existing trace.
8. **Expire waiting traces on read.** After lookup, return `COMPLETED` and
   `TTL_EXPIRED_FOR_EVENT` unchanged. Evaluate TTL for `STARTED` and `WAITING_OTHER_EVENT`
   when the latest event supplies a TTL. Order by `occurredAt` descending, then by the
   generated event row `id` descending. Add TTL to that event's timestamp. Persist expiry
   with a conditional PostgreSQL update matching the observed trace version and eligible status.
   If the update changes zero rows, reload the trace and evaluate the current state. Log expiry
   only when written. Test with controlled time and verify the public status with Hurl.
9. **Protect completed traces.** Reject POST to a completed trace before writing an event
   or changing trace state. Log the rejection. Draft response: HTTP 409. Add one POST-to-GET
   check showing the rejection and unchanged trace.
10. **Advance traces on subsequent events.** Accept matching and unexpected events on
    non-completed traces, including after expiry. A final event completes the trace. A
    non-final event updates the active wait only if it wins the timestamp and row ID ordering.
    If it has no next expectation, clear the named wait and set `STARTED`, keeping its
    deadline if it supplies a TTL. Log actual status changes,
    including expiry recovery, and accepted late
    arrivals. Store each accepted submission, including repeated IDs. Extend tests for clearing
    a wait, matching and unexpected arrivals, late arrivals, and repeated IDs.

Refine the open lifecycle rules in the assessment notes before implementing the affected slices.
