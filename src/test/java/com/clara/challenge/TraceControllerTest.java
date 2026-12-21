package com.clara.challenge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.clara.challenge.trace.Trace;
import com.clara.challenge.trace.TraceService;
import com.clara.challenge.trace.TraceStatus;
import org.junit.jupiter.api.Test;

class TraceControllerTest {

    @Test
    void getTrace_WhenServiceReturnsTrace_ReturnsItsStatus() {
        String traceId = "test-trace";
        var service = mock(TraceService.class);
        var controller = new TraceController(service);
        var trace = new Trace(traceId, TraceStatus.WAITING_OTHER_EVENT,
                null, null, null, null, 1);
        when(service.getTrace(traceId)).thenReturn(trace);

        Trace response = controller.getTrace(traceId);

        assertEquals(TraceStatus.WAITING_OTHER_EVENT, response.status());
    }
}
