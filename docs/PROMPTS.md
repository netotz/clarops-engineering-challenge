# Prompt summaries

- Review the assessment and starter. Identify requirements, exclusions, and AI disclosure rules.
- Verify Windows tools and Docker-backed startup. Write a separate PowerShell guide.
- Set up concise assessment notes and Codex guidance. Group prompt summaries and limit task-log edits.
- Draft endpoint, persistence, and trace slices with minimal tests. Keep JSON `finalEvent` and Java `isFinal`. Break timestamp ties by event row ID, allow TTL without a named expectation, and guard expiry with a conditional update.
- Analyze immutable completion, expiry recovery, and permissive ingestion. Accept repeated submissions, return open traces without an expectation to `STARTED`, and calculate TTL from `occurredAt`.
- Compare Spring Boot text logs with a PostgreSQL log table. Plan local file logging and confirm the active wait follows the greatest `occurredAt`.
- Create a minimal testing skill based on Microsoft's guidance for unit tests.
- Map the agreed behavior to a test matrix and assign the cases to development slices.
- Run Maven tests after each implementation attempt. Document manual Windows Hurl checks with explicit file paths, and start each new slice only when explicitly requested.
- Implement the GET and POST scaffolds, then wire GET to a `Trace` record and verify the stub status.
- Bind and validate POST input with an `Event` record and separate `EventResult` enum. Verify the final flag and scaffold responses.
- Add PostgreSQL tables and shared API/JPA models. Check whether records can be entities and explain the test for repeated event IDs.
- Split shared models by event and trace, assess the starter health check, and organize controllers and services by feature.
- Wire GET and POST through services to PostgreSQL. Keep the repositories and event count, and verify the POST-to-GET flow with Hurl.
- Implement trace creation, initial waiting, and completion in slice 7.
- Implement expiry on GET with a stored event-time deadline and a version-checked update.
- Reject events on completed traces and verify that the stored trace and event count stay unchanged. Name the boolean service action `tryReceiveEvent`.
- Advance non-completed traces on later events. Test recovery, ordering, and repeated IDs.
- Review the first ten slices for submission risks and add a root README index for the assessment and AI records.
- Validate event inputs, verify the root endpoint paths, and check whether CI can be added from Git.
- Automate PostgreSQL setup, JDK 21 Maven tests, Spring Boot startup, and all Hurl scenarios in GitHub Actions.
- Document platform-neutral local startup and Maven and Hurl verification. Link the guide from the root index.
- Provide one PowerShell block for Hurl. Prefer Java `var` for locals, reset the local database when the schema changes, and review unit test overlap.

