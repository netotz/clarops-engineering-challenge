package com.clara.challenge.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
    void tryReceiveEvent_WhenEventsAreOutOfOrderOrTied_UsesEventTimeThenRowId() {
        var traceId = UUID.randomUUID().toString();
        var occurredAt = Instant.EPOCH.plusSeconds(60);
        eventService.tryReceiveEvent(new Event("reused-id", traceId, "RECEIVED", EventResult.SUCCESS,
                occurredAt, "APPROVED", 30L, false));
        eventService.tryReceiveEvent(new Event("older-id", traceId, "OTHER", EventResult.SUCCESS,
                Instant.EPOCH, "IGNORED", 30L, false));
        var beforeTie = traceRepository.findByTraceId(traceId).orElseThrow();
        assertEquals("APPROVED", beforeTie.getNextExpectedEvent());

        eventService.tryReceiveEvent(new Event("reused-id", traceId, "APPROVED", EventResult.SUCCESS,
                occurredAt, "CONFIRMED", 60L, false));
        entityManager.flush();
        entityManager.clear();
        var trace = traceRepository.findByTraceId(traceId).orElseThrow();

        assertEquals("CONFIRMED", trace.getNextExpectedEvent());
        assertEquals(occurredAt.plusSeconds(60), trace.getNextExpectedBefore());
        assertEquals(3, traceRepository.countEventsByTraceId(traceId));
    }

    @ParameterizedTest
    @CsvSource({
        "APPROVED, CONFIRMED, 60, false, WAITING_OTHER_EVENT",
        "OTHER,    ,         ,   false, STARTED",
        "OTHER,    ,         ,   true,  COMPLETED"
    })
    void tryReceiveEvent_WhenTraceHasExpired_UpdatesStatusForAcceptedEvent(
            String eventName, String nextEvent, Long ttl, boolean isFinal, TraceStatus expected) {
        var traceId = UUID.randomUUID().toString();
        eventService.tryReceiveEvent(new Event("start", traceId, "RECEIVED", EventResult.SUCCESS,
                Instant.EPOCH, "APPROVED", 30L, false));
        var expired = traceService.getTrace(traceId).orElseThrow();
        assertEquals(TraceStatus.TTL_EXPIRED_FOR_EVENT, expired.getStatus());
        var occurredAt = Instant.EPOCH.plusSeconds(60);

        eventService.tryReceiveEvent(new Event("late", traceId, eventName, EventResult.SUCCESS,
                occurredAt, nextEvent, ttl, isFinal));
        entityManager.flush();
        entityManager.clear();
        var trace = traceRepository.findByTraceId(traceId).orElseThrow();

        assertEquals(expected, trace.getStatus());
        assertEquals(nextEvent, trace.getNextExpectedEvent());
        assertEquals(2, traceRepository.countEventsByTraceId(traceId));
    }

    @Test
    void tryReceiveEvent_WhenTraceIsCompleted_RejectsWithoutWriting() {
        var traceId = UUID.randomUUID().toString();
        var occurredAt = Instant.EPOCH;
        eventService.tryReceiveEvent(new Event("final-event", traceId, "FINISHED", EventResult.SUCCESS,
                occurredAt, null, null, true));
        var event = new Event("unexpected-event", traceId, "RECEIVED", EventResult.SUCCESS,
                occurredAt.plusSeconds(1), "APPROVED", 30L, false);

        var wasAccepted = eventService.tryReceiveEvent(event);
        entityManager.flush();
        entityManager.clear();
        var trace = traceService.getTrace(traceId)
                .orElseThrow();

        assertFalse(wasAccepted);
        assertEquals(1, trace.getEventsReceived());
        assertEquals(TraceStatus.COMPLETED, trace.getStatus());
    }

    @Test
    void getTrace_WhenEventTimeDeadlinePassed_PersistsExpiry() {
        var traceId = UUID.randomUUID().toString();
        var event = new Event("test-event", traceId, "RECEIVED", EventResult.SUCCESS,
                Instant.EPOCH, "APPROVED", 30L, false);
        eventService.tryReceiveEvent(event);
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
        trace.updateExpectation("APPROVED", Instant.EPOCH);
        entityManager.persist(trace);
        entityManager.flush();
        var observedVersion = trace.getVersion();
        trace.updateExpectation("CONFIRMED", Instant.EPOCH.plusSeconds(30));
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
    void tryReceiveEvent_WhenTraceIsNew_StoresWaitingStatusAndEventTimeDeadline() {
        var traceId = UUID.randomUUID().toString();
        var occurredAt = Instant.parse("2026-06-15T10:00:00Z");
        var event = new Event("test-event", traceId, "RECEIVED", EventResult.SUCCESS,
                occurredAt, "APPROVED", 30L, false);

        eventService.tryReceiveEvent(event);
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
    void tryReceiveEvent_WhenTraceExists_ExposesPersistedEventCount() {
        var traceId = UUID.randomUUID().toString();
        entityManager.persist(new Trace(traceId, TraceStatus.STARTED));
        var event = new Event("test-event", traceId, "RECEIVED", EventResult.ERROR,
                Instant.parse("2026-06-15T10:00:00Z"), null, null, false);

        eventService.tryReceiveEvent(event);
        entityManager.flush();
        entityManager.clear();
        var trace = traceService.getTrace(traceId)
                .orElseThrow();

        assertEquals(1, trace.getEventsReceived());
        assertEquals(TraceStatus.STARTED, trace.getStatus());
    }
}
