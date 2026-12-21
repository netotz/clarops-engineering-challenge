package com.clara.challenge.features.event;

import com.clara.challenge.models.event.Event;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventController {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(EventController.class);

    @PostMapping("/events")
    public ResponseEntity<Void> receiveEvent(@Valid @RequestBody Event event) {
        LOGGER.info("Event ingestion requested for traceId={} eventId={}, returning HTTP 501",
                event.getTraceId(), event.getEventId());

        return ResponseEntity
                .status(HttpStatus.NOT_IMPLEMENTED)
                .build();
    }
}
