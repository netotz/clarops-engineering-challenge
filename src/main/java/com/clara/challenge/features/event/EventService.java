package com.clara.challenge.features.event;

import com.clara.challenge.models.event.Event;
import com.clara.challenge.models.event.EventResult;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventService.class);

    private final EventRepository eventRepository;

    public void receiveEvent(Event event) {
        eventRepository.save(event);

        if (event.getResult() == EventResult.ERROR) {
            LOGGER.warn("Stored event with ERROR result for traceId={} eventId={}",
                    event.getTraceId(), event.getEventId());
        } else {
            LOGGER.info("Stored event for traceId={} eventId={}",
                    event.getTraceId(), event.getEventId());
        }
    }
}
