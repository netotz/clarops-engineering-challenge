GET {{base_url}}/traces/smoke-trace/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "smoke-trace"
jsonpath "$.status" == "STARTED"

GET {{base_url}}/traces/smoke-unknown-trace/status
HTTP 404
