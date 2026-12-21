package com.clara.challenge.features.event;

import com.clara.challenge.models.event.Event;
import com.clara.challenge.models.event.EventResult;
import com.clara.challenge.models.trace.TraceStatus;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventService.class);

    private final EventRepository eventRepository;

    @Transactional
    public boolean tryReceiveEvent(Event event) {
        var traceId = event.getTraceId();
        var wasCreated = eventRepository.insertTraceIfMissing(traceId) == 1;
        var trace = eventRepository
                .findTraceForUpdate(traceId)
                .orElseThrow();

        var previousStatus = trace.getStatus();

        if (previousStatus == TraceStatus.COMPLETED) {
            LOGGER.warn("Rejected event for completed traceId={} eventId={}", traceId, event.getEventId());

            return false;
        }

        if (event.isFinal()) {
            trace.complete();
        } else if (wasCreated) {
            var ttl = event.getNextEventTtlSeconds();
            var deadline = ttl == null ? null : event.getOccurredAt().plusSeconds(ttl);
            trace.initializeExpectation(event.getNextExpectedEvent(), deadline);
        }

        eventRepository.save(event);

        if (wasCreated) {
            LOGGER.info("Created trace for traceId={}", traceId);
        }

        if (trace.getStatus() != previousStatus) {
            LOGGER.info("Trace status changed for traceId={} eventId={} from={} to={}",
                    traceId, event.getEventId(), previousStatus, trace.getStatus());
        }

        if (event.getResult() == EventResult.ERROR) {
            LOGGER.warn("Stored event with ERROR result for traceId={} eventId={}",
                    event.getTraceId(), event.getEventId());
        } else {
            LOGGER.info("Stored event for traceId={} eventId={}",
                    event.getTraceId(), event.getEventId());
        }

        return true;
    }
}
