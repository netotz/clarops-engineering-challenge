GET {{base_url}}/traces/smoke-trace/status
HTTP 200
[Captures]
previous_count: jsonpath "$.eventsReceived"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "smoke-event",
  "traceId": "smoke-trace",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "finalEvent": true
}
HTTP 201

GET {{base_url}}/traces/smoke-trace/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "smoke-trace"
jsonpath "$.eventsReceived" > {{previous_count}}

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "invalid-smoke-event",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z"
}
HTTP 400
