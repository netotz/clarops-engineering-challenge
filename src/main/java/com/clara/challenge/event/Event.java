package com.clara.challenge.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record Event(
        @NotBlank String eventId,
        @NotBlank String traceId,
        @NotBlank String eventName,
        @NotNull EventResult result,
        @NotNull Instant occurredAt,
        String nextExpectedEvent,
        Long nextEventTtlSeconds,
        @JsonProperty("finalEvent") Boolean isFinal) {

    public Event {
        isFinal = Boolean.TRUE.equals(isFinal);
    }
}
