package com.clara.challenge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.clara.challenge.features.event.EventService;
import com.clara.challenge.features.trace.TraceService;
import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WatchdogHttpTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private JsonMapper mapper;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private TraceService traceService;

    @ParameterizedTest(name = "{0}={1} returns {2}")
    @CsvSource(delimiter = '|', value = {
            "nextEventTtlSeconds | null                 | 201",
            "nextEventTtlSeconds | 0                    | 201",
            "nextEventTtlSeconds | 30                   | 201",
            "nextEventTtlSeconds | -1                   | 400",
            "nextEventTtlSeconds | 1.5                  | 400",
            "nextEventTtlSeconds | 9223372036854775807  | 400",
            "nextExpectedEvent   | null                 | 201",
            "nextExpectedEvent   | \"APPROVED\"           | 201",
            "nextExpectedEvent   | \"   \"                | 400",
            "occurredAt          | \"0001-01-01T00:00:00Z\"        | 201",
            "occurredAt          | \"9999-12-31T23:59:59.999999Z\" | 201",
            "occurredAt          | \"0000-12-31T23:59:59Z\"        | 400",
            "occurredAt          | \"+10000-01-01T00:00:00Z\"      | 400",
            "occurredAt          | \"not-a-timestamp\"             | 400"
    })
    void postEvent_WhenFieldSupplied_ReturnsExpectedStatus(String field, String jsonValue, int status)
            throws IOException, InterruptedException {
        when(eventService.tryReceiveEvent(any())).thenReturn(true);
        var request = mapper.createObjectNode()
                .put("eventId", "event-1")
                .put("traceId", "trace-1")
                .put("eventName", "RECEIVED")
                .put("result", "SUCCESS")
                .put("occurredAt", "2026-06-15T10:00:00Z");
        request.set(field, mapper.readTree(jsonValue));
        var response = client.send(
                HttpRequest.newBuilder(uri("/events"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(request.toString()))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(status, response.statusCode(), response.body());
    }

    @Test
    void getEndpoints_UseRootPaths() throws IOException, InterruptedException {
        when(traceService.getTrace("route-trace"))
                .thenReturn(Optional.of(new Trace("route-trace", TraceStatus.STARTED)));

        var trace = get("/traces/route-trace/status");
        var health = get("/health");
        var oldRoute = get("/api/traces/route-trace/status");

        assertEquals(200, trace.statusCode());
        assertTrue(trace.body().contains("route-trace"));
        assertEquals(200, health.statusCode());
        assertEquals("clarops sr engineer challenge", health.body());
        assertEquals(404, oldRoute.statusCode());
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return client.send(HttpRequest.newBuilder(uri(path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
