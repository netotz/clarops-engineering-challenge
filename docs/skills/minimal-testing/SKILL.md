---
name: minimal-testing
description: Design and generate minimal JUnit, PostgreSQL integration, and Hurl tests for the watchdog.
---

# Minimal testing

- Start with the smallest case that proves each required behavior. Use only the inputs, setup,
  and assertions needed for that behavior. Add cases for distinct rules or regression risks.
- Name unit tests for the method, scenario, and expected outcome. Separate arrange, act, and
  assert. Use a single action and assert observable behavior. Keep fixtures local, use meaningful
  values, and avoid branching or reproducing production logic in assertions.
- Keep unit tests fast, isolated, and repeatable. Use a stub for a dependency when needed and
  control time when testing TTL. Use PostgreSQL only in integration tests.
- Use Hurl for essential HTTP behavior. Reuse existing scenarios, use isolated test IDs, and
  assert the relevant status code and response fields. Prove writes through a public read when
  the contract exposes the effect. Use a focused integration test for otherwise invisible
  persistence effects.

The unit-test conventions adapt [Microsoft's .NET unit-testing best practices](https://learn.microsoft.com/en-us/dotnet/core/testing/unit-testing-best-practices).
