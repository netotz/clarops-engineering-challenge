# Clarops assessment

- Use [docs/README.md](docs/README.md) for assessment context and decisions. Preserve the
  original `README.md` and `SETUP.md` unless the user requests changes.
- Keep changes scoped to the user request. Commit only the files the user authorizes.
- Use the [minimal-testing skill](docs/skills/minimal-testing/SKILL.md) when generating tests.
- User knows C# and is new to Java syntax. When explaining Java code, use short C# analogies where Java syntax
  or semantics differ.

## Implement one slice at a time

- Start each slice only when the user explicitly asks. Wait for that request after finishing
  the current slice.
- After each implementation attempt, including partial work, run `mvn test`, start the
  service once with `mvn spring-boot:run`, and run the applicable Hurl tests against it.
  Reuse the running PostgreSQL service and the available Hurl executable.
- Use Hurl as the live API check. Make a separate request only when an affected behavior
  lacks Hurl coverage. Run Spotless only when the user asks.
- Finish the current slice with passing tests and a working service before moving on.

## Update the assessment records as work happens

- [docs/PROMPTS.md](docs/PROMPTS.md) — Summarize prompts by topic in a few short sentences each.
  Merge related follow-ups into the existing summary. Add an entry for a new topic only.
  Summarize user prompts in the AI usage records. Preserve exact prompt text only when
  explicitly required for submission.
- [docs/AI_USAGE.md](docs/AI_USAGE.md) — Record Codex and other tools used. Update the log when
  there is new assisted work, a suggestion accepted or rejected, a correction, or manual review.
  Include the reason for rejected suggestions and distinguish candidate decisions from AI output.
- [docs/TASKS.md](docs/TASKS.md) — Update only when the user explicitly asks to change the task
  list or requests implementation of an assessment feature or change. In the latter case,
  record the concrete task before implementation. Keep tasks small and scoped.
- [docs/README.md](docs/README.md) — Capture problem understanding, assumptions, decisions,
  trade-offs, run and Hurl instructions, and API examples as they become available.
- [WINDOWS_SETUP.md](WINDOWS_SETUP.md) — Keep Windows-specific setup and health-check instructions here.
