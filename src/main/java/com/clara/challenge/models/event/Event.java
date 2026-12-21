package com.clara.challenge.models.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;

@Getter
@Entity
@Table(schema = "clarops_challenge_schema", name = "events")
public class Event {

    @Id
    @JsonIgnore
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    @NotBlank
    private String eventId;

    @Column(name = "trace_id", nullable = false)
    @NotBlank
    private String traceId;

    @Column(name = "event_name", nullable = false)
    @NotBlank
    private String eventName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private EventResult result;

    @Column(name = "occurred_at", nullable = false)
    @NotNull
    private Instant occurredAt;

    @Column(name = "next_expected_event")
    private String nextExpectedEvent;

    @Column(name = "next_event_ttl_seconds")
    private Long nextEventTtlSeconds;

    @Column(name = "is_final", nullable = false)
    private boolean isFinal;

    protected Event() {}

    @JsonCreator
    public Event(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("traceId") String traceId,
            @JsonProperty("eventName") String eventName,
            @JsonProperty("result") EventResult result,
            @JsonProperty("occurredAt") Instant occurredAt,
            @JsonProperty("nextExpectedEvent") String nextExpectedEvent,
            @JsonProperty("nextEventTtlSeconds") Long nextEventTtlSeconds,
            @JsonProperty("finalEvent") Boolean isFinal) {
        this.eventId = eventId;
        this.traceId = traceId;
        this.eventName = eventName;
        this.result = result;
        this.occurredAt = occurredAt;
        this.nextExpectedEvent = nextExpectedEvent;
        this.nextEventTtlSeconds = nextEventTtlSeconds;
        this.isFinal = Boolean.TRUE.equals(isFinal);
    }

    @JsonProperty("finalEvent")
    public boolean isFinal() {
        return isFinal;
    }
}
