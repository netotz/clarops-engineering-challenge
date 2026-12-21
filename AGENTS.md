# Clarops assessment

- Use [docs/README.md](docs/README.md) for assessment context and decisions. Preserve the
  original `README.md` and `SETUP.md` unless the user requests changes.
- Keep changes scoped to the user request. Commit only the files the user authorizes.
- Use the [minimal-testing skill](docs/skills/minimal-testing/SKILL.md) when generating tests.
- User knows C# and is new to Java syntax. When explaining Java code, use short C# analogies where Java syntax
  or semantics differ.

## Organize code by feature

- Keep each watchdog feature's controller, service, and feature-specific repository together
  under `features/<feature>`. Mirror feature packages in tests.
- Keep shared domain and persistence models under `models/<model>`. Avoid dependencies
  between feature packages when both can work with a shared model.

## Implement one slice at a time

- Start each slice only when the user explicitly asks. Wait for that request after finishing
  the current slice.
- After each implementation attempt, including partial work, run `mvn test`.
- The user runs the live Hurl checks using [WINDOWS_SETUP.md](WINDOWS_SETUP.md#run-hurl-manually).
  Run Hurl, start the service for live verification, or run Spotless only when asked.
- Report the Maven result and whether live Hurl verification is pending before finishing a slice.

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
