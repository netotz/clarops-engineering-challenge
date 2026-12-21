package com.clara.challenge.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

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
class PersistenceMappingTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistEvents_WhenExternalIdRepeats_AssignsDistinctRowIds() {
        String traceId = UUID.randomUUID().toString();
        var trace = new Trace(traceId, TraceStatus.STARTED);
        String eventId = "test-event";
        Instant occurredAt = Instant.parse("2026-06-15T10:00:00Z");
        var first = new Event(eventId, traceId, "RECEIVED", EventResult.SUCCESS, occurredAt,
                null, null, false);
        var second = new Event(eventId, traceId, "RECEIVED", EventResult.SUCCESS, occurredAt,
                null, null, false);

        entityManager.persist(trace);
        entityManager.persist(first);
        entityManager.persist(second);
        entityManager.flush();
        entityManager.clear();

        assertNotEquals(first.getId(), second.getId());
        assertEquals(eventId, entityManager.find(Event.class, first.getId()).getEventId());
        assertEquals(eventId, entityManager.find(Event.class, second.getId()).getEventId());
        assertEquals(TraceStatus.STARTED, entityManager.find(Trace.class, trace.getId()).getStatus());
    }
}
