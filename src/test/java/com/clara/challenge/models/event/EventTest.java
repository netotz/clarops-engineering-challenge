package com.clara.challenge.models.event;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class EventTest {

    private final JsonMapper mapper = JsonMapper
            .builder()
            .build();

    @Test
    void readEvent_WhenFinalEventIsTrue_MarksEventFinal() {
        Event event = mapper
                .readValue("""
                        {"finalEvent": true}
                        """,
                        Event.class);

        assertTrue(event.isFinal());
    }

    @Test
    void readEvent_WhenFinalEventIsOmitted_DefaultsToFalse() {
        Event event = mapper.readValue("{}", Event.class);

        assertFalse(event.isFinal());
    }
}
