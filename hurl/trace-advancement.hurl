POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "start",
  "traceId": "advance-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{occurred_at}}",
  "nextExpectedEvent": "APPROVED",
  "nextEventTtlSeconds": 300
}
HTTP 201

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "repeated-id",
  "traceId": "advance-{{run_id}}",
  "eventName": "APPROVED",
  "result": "SUCCESS",
  "occurredAt": "{{final_occurred_at}}",
  "nextExpectedEvent": "CONFIRMED",
  "nextEventTtlSeconds": 300
}
HTTP 201

GET {{base_url}}/traces/advance-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.nextExpectedEvent" == "CONFIRMED"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "older",
  "traceId": "advance-{{run_id}}",
  "eventName": "OTHER",
  "result": "SUCCESS",
  "occurredAt": "{{expired_occurred_at}}",
  "nextExpectedEvent": "IGNORED",
  "nextEventTtlSeconds": 300
}
HTTP 201

GET {{base_url}}/traces/advance-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.nextExpectedEvent" == "CONFIRMED"
jsonpath "$.eventsReceived" == 3

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "repeated-id",
  "traceId": "advance-{{run_id}}",
  "eventName": "UNEXPECTED",
  "result": "SUCCESS",
  "occurredAt": "{{final_occurred_at}}",
  "nextExpectedEvent": "REVIEWED",
  "nextEventTtlSeconds": 300
}
HTTP 201

GET {{base_url}}/traces/advance-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.nextExpectedEvent" == "REVIEWED"
jsonpath "$.eventsReceived" == 4

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "repeated-id",
  "traceId": "advance-{{run_id}}",
  "eventName": "UNEXPECTED",
  "result": "SUCCESS",
  "occurredAt": "{{final_occurred_at}}",
  "nextExpectedEvent": "REVIEWED",
  "nextEventTtlSeconds": 300
}
HTTP 201

GET {{base_url}}/traces/advance-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.eventsReceived" == 5

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "clear-wait",
  "traceId": "advance-{{run_id}}",
  "eventName": "REVIEWED",
  "result": "SUCCESS",
  "occurredAt": "{{final_occurred_at}}"
}
HTTP 201

GET {{base_url}}/traces/advance-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "STARTED"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
