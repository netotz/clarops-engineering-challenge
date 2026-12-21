INSERT INTO clarops_challenge_schema.traces (trace_id, status)
VALUES ('smoke-trace', 'STARTED')
ON CONFLICT (trace_id) DO NOTHING;
