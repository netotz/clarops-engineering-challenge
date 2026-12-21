package com.clara.challenge.features.trace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class TraceControllerTest {

    @Test
    void getTrace_WhenServiceReturnsTrace_ReturnsItsStatus() {
        String traceId = "test-trace";
        var service = mock(TraceService.class);
        var controller = new TraceController(service);
        var trace = new Trace(traceId, TraceStatus.WAITING_OTHER_EVENT);
        when(service.getTrace(traceId)).thenReturn(Optional.of(trace));

        var response = controller.getTrace(traceId);

        assertEquals(TraceStatus.WAITING_OTHER_EVENT, response.getBody().getStatus());
    }

    @Test
    void serializeTrace_WhenUsedAsResponse_HidesPersistenceFields() {
        var trace = new Trace("test-trace", TraceStatus.STARTED);

        JsonNode json = JsonMapper.builder()
                .build()
                .valueToTree(trace);

        assertEquals(7, json.size());
        assertFalse(json.has("id"));
        assertFalse(json.has("version"));
    }
}
