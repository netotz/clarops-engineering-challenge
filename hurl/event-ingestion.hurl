POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "smoke-event",
  "traceId": "smoke-event-trace",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "finalEvent": true
}
HTTP 501

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "invalid-smoke-event",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z"
}
HTTP 400
