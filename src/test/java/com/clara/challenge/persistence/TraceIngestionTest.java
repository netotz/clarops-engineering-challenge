package com.clara.challenge.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.clara.challenge.features.event.EventService;
import com.clara.challenge.features.trace.TraceRepository;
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
    private TraceRepository traceRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void getTrace_WhenEventTimeDeadlinePassed_PersistsExpiry() {
        var traceId = UUID.randomUUID().toString();
        var event = new Event("test-event", traceId, "RECEIVED", EventResult.SUCCESS,
                Instant.EPOCH, "APPROVED", 30L, false);
        eventService.receiveEvent(event);
        entityManager.flush();
        entityManager.clear();

        traceService.getTrace(traceId).orElseThrow();
        entityManager.clear();
        var trace = traceRepository.findByTraceId(traceId).orElseThrow();

        assertEquals(TraceStatus.TTL_EXPIRED_FOR_EVENT, trace.getStatus());
    }

    @Test
    void expireIfCurrent_WhenVersionIsStale_PreservesTheNewWait() {
        var trace = new Trace(UUID.randomUUID().toString(), TraceStatus.STARTED);
        trace.initializeExpectation("APPROVED", Instant.EPOCH);
        entityManager.persist(trace);
        entityManager.flush();
        var observedVersion = trace.getVersion();
        trace.initializeExpectation("CONFIRMED", Instant.EPOCH.plusSeconds(30));
        entityManager.flush();

        var updatedRows = traceRepository.expireIfCurrent(trace.getId(), observedVersion,
                TraceStatus.WAITING_OTHER_EVENT, TraceStatus.TTL_EXPIRED_FOR_EVENT,
                Instant.EPOCH.plusSeconds(60));
        var current = traceRepository.findById(trace.getId()).orElseThrow();

        assertEquals(0, updatedRows);
        assertEquals(TraceStatus.WAITING_OTHER_EVENT, current.getStatus());
        assertEquals("CONFIRMED", current.getNextExpectedEvent());
    }

    @Test
    void receiveEvent_WhenTraceIsNew_StoresWaitingStatusAndEventTimeDeadline() {
        var traceId = UUID.randomUUID().toString();
        var occurredAt = Instant.parse("2026-06-15T10:00:00Z");
        var event = new Event("test-event", traceId, "RECEIVED", EventResult.SUCCESS,
                occurredAt, "APPROVED", 30L, false);

        eventService.receiveEvent(event);
        entityManager.flush();
        entityManager.clear();
        var trace = traceRepository.findByTraceId(traceId)
                .orElseThrow();

        assertEquals(TraceStatus.WAITING_OTHER_EVENT, trace.getStatus());
        assertEquals("APPROVED", trace.getNextExpectedEvent());
        assertEquals(occurredAt.plusSeconds(30), trace.getNextExpectedBefore());
        assertEquals(1, traceRepository.countEventsByTraceId(traceId));
    }

    @Test
    void receiveEvent_WhenTraceExists_ExposesPersistedEventCount() {
        var traceId = UUID.randomUUID().toString();
        entityManager.persist(new Trace(traceId, TraceStatus.STARTED));
        var event = new Event("test-event", traceId, "RECEIVED", EventResult.ERROR,
                Instant.parse("2026-06-15T10:00:00Z"), null, null, false);

        eventService.receiveEvent(event);
        entityManager.flush();
        entityManager.clear();
        var trace = traceService.getTrace(traceId)
                .orElseThrow();

        assertEquals(1, trace.getEventsReceived());
        assertEquals(TraceStatus.STARTED, trace.getStatus());
    }
}
