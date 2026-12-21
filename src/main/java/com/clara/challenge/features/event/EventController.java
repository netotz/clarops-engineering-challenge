package com.clara.challenge.features.event;

import com.clara.challenge.models.event.Event;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping("/events")
    public ResponseEntity<Void> receiveEvent(@Valid @RequestBody Event event) {
        var wasAccepted = eventService.tryReceiveEvent(event);

        return ResponseEntity
                .status(wasAccepted ? HttpStatus.CREATED : HttpStatus.CONFLICT)
                .build();
    }
}
