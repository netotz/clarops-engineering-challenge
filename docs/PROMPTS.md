# Prompt summaries

- Review the assessment and starter. Identify requirements, exclusions, and AI disclosure rules.
- Verify Windows tools and Docker-backed startup. Write a separate PowerShell guide.
- Set up concise assessment notes and Codex guidance. Group prompt summaries and limit task-log edits.
- Draft endpoint, persistence, and trace slices with minimal tests. Keep JSON `finalEvent` and Java `isFinal`. Break timestamp ties by event row ID, allow TTL without a named expectation, and guard expiry with a conditional update.
- Analyze immutable completion, expiry recovery, and permissive ingestion. Accept repeated submissions, return open traces without an expectation to `STARTED`, and calculate TTL from `occurredAt`.
- Compare Spring Boot text logs with a PostgreSQL log table. Plan local file logging and confirm the active wait follows the greatest `occurredAt`.
- Create a minimal testing skill based on Microsoft's guidance for unit tests.
- Map the agreed behavior to a test matrix and assign the cases to development slices.
- Verify tests and service startup after each implementation attempt. Start each new slice only when explicitly requested.

