POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "started-event",
  "traceId": "started-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{occurred_at}}"
}
HTTP 201

GET {{base_url}}/traces/started-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "STARTED"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "waiting-event",
  "traceId": "waiting-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{occurred_at}}",
  "nextExpectedEvent": "APPROVED",
  "nextEventTtlSeconds": 300
}
HTTP 201

GET {{base_url}}/traces/waiting-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.nextExpectedEvent" == "APPROVED"
jsonpath "$.nextExpectedBefore" exists

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "final-event",
  "traceId": "started-{{run_id}}",
  "eventName": "FINISHED",
  "result": "ERROR",
  "occurredAt": "{{final_occurred_at}}",
  "finalEvent": true
}
HTTP 201

GET {{base_url}}/traces/started-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "COMPLETED"
jsonpath "$.lastEventResult" == "ERROR"

POST {{base_url}}/events
Content-Type: application/json
{
  "eventId": "event-after-completion",
  "traceId": "started-{{run_id}}",
  "eventName": "RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "{{final_occurred_at}}",
  "nextExpectedEvent": "APPROVED",
  "nextEventTtlSeconds": 30
}
HTTP 409

GET {{base_url}}/traces/started-{{run_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "COMPLETED"
jsonpath "$.eventsReceived" == 2
