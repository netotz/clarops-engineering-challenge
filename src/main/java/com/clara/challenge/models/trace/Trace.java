package com.clara.challenge.models.trace;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
@Table(schema = "clarops_challenge_schema", name = "traces")
public class Trace {

    @Id
    @JsonIgnore
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trace_id", nullable = false, unique = true)
    private String traceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TraceStatus status;

    @Version
    @JsonIgnore
    private long version;

    @Transient
    private String lastEventName;

    @Transient
    private String lastEventResult;

    @Column(name = "next_expected_event")
    private String nextExpectedEvent;

    @Column(name = "next_expected_before")
    private Instant nextExpectedBefore;

    @Transient
    @Setter
    private long eventsReceived;

    protected Trace() {}

    public Trace(String traceId, TraceStatus status) {
        this.traceId = traceId;
        this.status = status;
    }

    public void updateExpectation(String eventName, Instant deadline) {
        var isNamedWait = eventName != null && deadline != null;
        nextExpectedEvent = isNamedWait ? eventName : null;
        nextExpectedBefore = deadline;
        status = isNamedWait ? TraceStatus.WAITING_OTHER_EVENT : TraceStatus.STARTED;
    }

    public void complete() {
        status = TraceStatus.COMPLETED;
        nextExpectedEvent = null;
        nextExpectedBefore = null;
    }

    public void describeLastEvent(String eventName, String eventResult) {
        lastEventName = eventName;
        lastEventResult = eventResult;
    }
}
