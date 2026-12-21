package com.clara.challenge.features.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.clara.challenge.models.event.Event;
import com.clara.challenge.models.event.EventResult;
import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EventServiceTest {

    @ParameterizedTest(name = "new={0}, next={1}, final={2}, result={3} -> {4}")
    @CsvSource({
            "true,  ,         false, SUCCESS, STARTED",
            "true,  APPROVED, false, SUCCESS, WAITING_OTHER_EVENT",
            "true,  ,         true,  SUCCESS, COMPLETED",
            "false, ,         true,  ERROR,   COMPLETED"
    })
    void tryReceiveEvent_WhenStatusRuleApplies_PersistsExpectedStatus(
            boolean wasCreated, String nextEvent, boolean isFinal, EventResult result,
            TraceStatus expected) {
        var repository = mock(EventRepository.class);
        var service = new EventService(repository);
        var traceId = "test-trace";
        var trace = new Trace(traceId, TraceStatus.STARTED);
        var event = new Event("test-event", traceId, "RECEIVED", result,
                Instant.parse("2026-06-15T10:00:00Z"), nextEvent, nextEvent == null ? null : 30L,
                isFinal);
        when(repository.insertTraceIfMissing(traceId)).thenReturn(wasCreated ? 1 : 0);
        when(repository.findTraceForUpdate(traceId)).thenReturn(Optional.of(trace));

        service.tryReceiveEvent(event);

        assertEquals(expected, trace.getStatus());
    }
}
