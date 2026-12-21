# Draft development iterations

Keep the project runnable and the current tests passing after each slice. Replace scaffold
expectations as the endpoints gain behavior.

1. **GET route scaffold.** Add `GET /traces/{traceId}/status` with an empty HTTP 200.
   Add a Hurl smoke test for the route.
2. **POST route scaffold.** Add `POST /events` with HTTP 501 while ingestion is unimplemented.
   Add a Hurl smoke test that sends example event JSON and checks the response.
3. **Trace model and GET response.** Define a Java `record` with the seven trace response fields
   in the assessment notes. Wire GET to return a trace status from an in-memory stub. Add a
   unit test that supplies a fake trace and checks the returned status. Update the Hurl test
   to assert the status in the response.
4. **Event model and POST input.** Define a Java `record` for the event contract without
   metadata. Wire POST to deserialize the request into that record. Add a focused unit test
   for request handling and update the Hurl test to exercise the typed input. Persistence
   remains a later slice.

5. **Database schema and ORM mappings.** Add trace and event tables to
   `docker/init-scripts/db/01-init-schema.sql`. Map ordinary Java `@Entity` classes with
   Jakarta Persistence and Hibernate. Keep the records from slices 3 and 4 as API contracts.
   Define keys and constraints so the next slice can insert an event before trace creation
   is implemented. Verify the schema and mappings against PostgreSQL.
6. **Service layer and persistence.** Wire the controllers to a service. The GET method
   looks up a trace by ID and maps it to the response record. The POST method maps the
   request record to an event entity and saves it. Use Spring Data `JpaRepository` interfaces
   as in the starter's health feature. Test GET with a seeded trace and verify POST persists
   an event. Update the Hurl checks to match the implemented HTTP responses.

Defer trace creation from events, state transitions, and TTL until the tracing behavior is clarified.
