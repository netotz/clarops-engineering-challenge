package com.clara.challenge.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.clara.challenge.features.event.EventService;
import com.clara.challenge.features.trace.TraceService;
import com.clara.challenge.models.event.Event;
import com.clara.challenge.models.event.EventResult;
import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class TraceIngestionTest {

    @Autowired
    private EventService eventService;

    @Autowired
    private TraceService traceService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void receiveEvent_WhenTraceExists_ExposesPersistedEventCount() {
        String traceId = UUID.randomUUID().toString();
        entityManager.persist(new Trace(traceId, TraceStatus.STARTED));
        var event = new Event("test-event", traceId, "RECEIVED", EventResult.ERROR,
                Instant.parse("2026-06-15T10:00:00Z"), null, null, false);

        eventService.receiveEvent(event);
        entityManager.flush();
        entityManager.clear();
        Trace trace = traceService.getTrace(traceId)
                .orElseThrow();

        assertEquals(1, trace.getEventsReceived());
        assertEquals(TraceStatus.STARTED, trace.getStatus());
    }
}
