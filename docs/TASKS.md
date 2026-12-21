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

Later slices to refine include PostgreSQL schema and initialization DDL, persistent ingestion
and trace lookup, and state transitions with TTL. Complete the required unit and Hurl coverage
as those behaviors land.
