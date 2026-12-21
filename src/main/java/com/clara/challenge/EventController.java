package com.clara.challenge;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventController {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(EventController.class);

    @PostMapping("/events")
    public ResponseEntity<Void> receiveEvent() {
        LOGGER.info("Event ingestion requested, returning HTTP 501");

        return ResponseEntity
                .status(HttpStatus.NOT_IMPLEMENTED)
                .build();
    }
}
