package com.clara.challenge.trace;

import java.time.Instant;

public record Trace(
        String traceId,
        TraceStatus status,
        String lastEventName,
        String lastEventResult,
        String nextExpectedEvent,
        Instant nextExpectedBefore,
        long eventsReceived) {}
