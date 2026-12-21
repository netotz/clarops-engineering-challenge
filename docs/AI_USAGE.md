# AI usage

## Tools used

- OpenAI Codex.

## Prompts

See the [session prompt summaries](PROMPTS.md). Record the exact unit-test standard prompt
and any prompts used to generate or refine Hurl tests when that work begins.

Scaffold requests covered `GET-1` and `POST-1` in the [test matrix](README.md#test-matrix).

## Work assisted by AI

- Reviewed the assessment and starter code.
- Checked prerequisites and verified the starter health endpoint against PostgreSQL.
- Drafted the Windows setup guide and initialized these assessment notes.
- Drafted repository guidance for keeping the assessment records current during Codex work.
- Condensed the assessment into a working reference and grouped prompt summaries by topic.
- Drafted runnable development slices from the candidate's plan and recorded the metadata decision.
- Checked the starter ORM and documented schema and service slices using Spring Data JPA.
- Organized the candidate's trace lifecycle decisions and adapted Microsoft guidance into a minimal-testing skill.
- Recorded the candidate's decision to combine trace creation with status updates and use `isFinal`.
- Organized the candidate's permissive ingestion policy and highlighted duplicate and no-successor cases for review.
- Replaced the AI suggestion to acknowledge retries as no-ops with the candidate's decision
  to store each accepted submission. Documented the remaining status and optional-TTL questions.
- Recorded the candidate's `STARTED` transition and TTL clock decisions. Compared console,
  file, and PostgreSQL logging.
- Incorporated the candidate's decision to use local Spring Boot file logging in the relevant slices.
- Corrected an AI-introduced arrival-order assumption after the candidate confirmed that the latest event is selected by `occurredAt`.
- Documented the generated event row ID, tie-break rule, and TTL without a named expectation. Checked the assessment's `finalEvent` JSON contract.
- Recorded the candidate's choice to guard expiry with a conditional PostgreSQL update.
- Drafted the test matrix and mapped its cases to development slices using the minimal-testing skill.
- Implemented the GET scaffold, local logging, and the corresponding Hurl smoke test.
- Implemented the POST scaffold and its Hurl smoke test.
- Added the trace response record, stub service, and GET controller and Hurl checks for `GET-2`.
- Applied the candidate's model-only naming convention to the trace types.
- Added the event input record, request validation, and unit and Hurl checks for `POST-2`.
- Added the watchdog schema and JPA entities and implemented the PostgreSQL mapping check `DB-1`.
- Checked Jakarta Persistence's entity requirements and consolidated the records and entities
  into shared model classes at the candidate's request.
- Checked health and feature layout guidance, retained the seeded database check, and grouped
  endpoint code by feature.
- Wired both watchdog endpoints to persistence and verified the seeded POST-to-GET flow with Hurl.
- Added transactional trace creation, first-event deadlines, and completion. Drafted unit,
  PostgreSQL, and Hurl cases for those transitions.
- Recorded the candidate's decision to reset the disposable development database on schema changes
  and define the full schema in the initialization script.
- Implemented read-time expiry and tested deadline boundaries and a stale PostgreSQL update.
- Added the completed-trace guard and PostgreSQL and Hurl cases for rejected writes.
- Implemented later-event transitions and drafted PostgreSQL and Hurl cases for recovery,
  event-time ordering, and repeated submissions.
- Reviewed the first ten slices against the assessment and added a reviewer index to the root README.
- Added HTTP input validation, tests for accepted and rejected field values, and verified route
  coverage after removing the starter prefix. Researched CLI workflow setup.
- Added the GitHub Actions workflow for the Maven and Hurl test suites.
- Compared the starter infrastructure with the current project and documented local startup and testing.

## Accepted suggestions

- Use the database-backed health response to verify application and PostgreSQL connectivity.

## Rejected suggestions and manual corrections

- Keep the original setup guide intact. The candidate directed Codex to move its Windows
  instructions to a separate file.

## Manual review

- Windows guide worked, kept.
