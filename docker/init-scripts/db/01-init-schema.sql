-- ============================================================
-- Clarops Challenge — Initial Schema
-- Distributed event tracking, TTL expiration, and operational
-- flow analysis.
-- Idempotent — safe to re-execute.
-- ============================================================
CREATE
  SCHEMA IF NOT EXISTS clarops_challenge_schema;
SET
search_path TO clarops_challenge_schema;

-- -------------------------
-- health
-- Single-row table used by the health endpoint.
-- -------------------------
CREATE
  TABLE
    IF NOT EXISTS health(
      id BIGSERIAL PRIMARY KEY,
      message VARCHAR(255) NOT NULL
    );

INSERT
  INTO
    health(message) SELECT
      'clarops sr engineer challenge'
    WHERE
      NOT EXISTS(
        SELECT
          1
        FROM
          health
      );

CREATE TABLE IF NOT EXISTS traces (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    trace_id TEXT NOT NULL UNIQUE,
    status TEXT NOT NULL CHECK (status IN ('STARTED', 'WAITING_OTHER_EVENT', 'TTL_EXPIRED_FOR_EVENT', 'COMPLETED')),
    next_expected_event TEXT,
    next_expected_before TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS events (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id TEXT NOT NULL,
    trace_id TEXT NOT NULL,
    event_name TEXT NOT NULL,
    result TEXT NOT NULL CHECK (result IN ('SUCCESS', 'ERROR')),
    occurred_at TIMESTAMPTZ NOT NULL,
    next_expected_event TEXT,
    next_event_ttl_seconds BIGINT,
    is_final BOOLEAN NOT NULL
);

CREATE INDEX IF NOT EXISTS events_trace_latest_idx
    ON events (trace_id, occurred_at DESC, id DESC);
