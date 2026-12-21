POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "expired-named-event",
  "traceId": "expired-named-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{expired_occurred_at}}",
  "nextExpectedEvent": "APPROVED",
  "nextEventTtlSeconds": 30
}
HTTP 201

GET {{base_url}}/traces/expired-named-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "TTL_EXPIRED_FOR_EVENT"
jsonpath "$.nextExpectedEvent" == "APPROVED"

GET {{base_url}}/traces/expired-named-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "TTL_EXPIRED_FOR_EVENT"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "recover-matching",
  "traceId": "expired-named-{{run_id}}",
  "eventName": "APPROVED",
  "result": "SUCCESS",
  "occurredAt": "{{occurred_at}}",
  "nextExpectedEvent": "CONFIRMED",
  "nextEventTtlSeconds": 300
}
HTTP 201

GET {{base_url}}/traces/expired-named-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.nextExpectedEvent" == "CONFIRMED"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "timed-start-event",
  "traceId": "timed-start-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{occurred_at}}",
  "nextEventTtlSeconds": 300
}
HTTP 201

GET {{base_url}}/traces/timed-start-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "STARTED"
jsonpath "$.nextExpectedBefore" isString

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "expired-unnamed-event",
  "traceId": "expired-unnamed-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{expired_occurred_at}}",
  "nextEventTtlSeconds": 30
}
HTTP 201

GET {{base_url}}/traces/expired-unnamed-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "TTL_EXPIRED_FOR_EVENT"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "recover-final",
  "traceId": "expired-unnamed-{{run_id}}",
  "eventName": "FINISHED",
  "result": "SUCCESS",
  "occurredAt": "{{occurred_at}}",
  "finalEvent": true
}
HTTP 201

GET {{base_url}}/traces/expired-unnamed-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "COMPLETED"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "expired-other-event",
  "traceId": "expired-other-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{expired_occurred_at}}",
  "nextExpectedEvent": "APPROVED",
  "nextEventTtlSeconds": 30
}
HTTP 201

GET {{base_url}}/traces/expired-other-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "TTL_EXPIRED_FOR_EVENT"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "recover-unexpected",
  "traceId": "expired-other-{{run_id}}",
  "eventName": "UNEXPECTED",
  "result": "SUCCESS",
  "occurredAt": "{{occurred_at}}"
}
HTTP 201

GET {{base_url}}/traces/expired-other-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "STARTED"
jsonpath "$.nextExpectedEvent" == null
